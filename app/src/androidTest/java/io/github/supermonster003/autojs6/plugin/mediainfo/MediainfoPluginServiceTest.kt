package io.github.supermonster003.autojs6.plugin.mediainfo

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.autojs.plugin.common.api.PluginCapabilityKeys
import org.autojs.plugin.mediainfo.api.IMediainfoPlugin
import org.autojs.plugin.mediainfo.api.MediainfoOptionKeys
import org.autojs.plugin.mediainfo.api.MediainfoPluginCapabilityKeys
import org.autojs.plugin.mediainfo.api.MediainfoPluginIds
import org.autojs.plugin.mediainfo.api.MediainfoSnapshotSchemas
import org.json.JSONObject
import org.mediainfo.android.MediaInfo
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class MediainfoPluginServiceTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun sourceIdentityIsPreservedAcrossSnapshotSchemasAndCacheEntries() {
        withBoundPlugin { plugin ->
            val file = createWaveFile()
            try {
                for (name in listOf("/storage/emulated/0/Movies/媒体:01.wav", "/storage/emulated/0/Other/媒体:01.wav")) {
                    for (schema in MediainfoSnapshotSchemas.VALUES) {
                        val options = Bundle().apply {
                            putString(MediainfoOptionKeys.SCHEMA, schema)
                            putString(MediainfoOptionKeys.SOURCE_NAME, name)
                        }
                        val result = withMediaDescriptor(file) { JSONObject(plugin.snapshot(it, file.name, options)) }
                        assertTrue(result.getString("inform"), result.getString("inform").contains(" : $name\r\n"))
                        assertFalse(result.toString().contains(MediaInputAccess.TEMP_FILE_PREFIX))
                        if (schema == MediainfoSnapshotSchemas.V1) {
                            assertEquals(file.name, result.getString("fileName"))
                            assertEquals(name, result.getJSONObject("sections").getJSONArray("file").getJSONObject(0).getString("completeName"))
                        } else {
                            assertEquals(file.name, result.getJSONObject("file").getString("name"))
                        }
                    }
                    assertEquals(name, withMediaDescriptor(file) { plugin.get(it, name, "general", 0, "CompleteName") })
                }
            } finally { file.delete() }
        }
    }

    @Test
    fun streamCountsAndInfoKindsAreAvailableThroughBinder() {
        withBoundPlugin { plugin ->
            val file = createWaveFile()
            try {
                repeat(2) {
                    assertEquals(1, withMediaDescriptor(file) { plugin.countGet(it, file.name, "audio") })
                    assertEquals(0, withMediaDescriptor(file) { plugin.countGet(it, file.name, "text") })
                    assertEquals("8000", withMediaDescriptor(file) { plugin.get(it, file.name, "audio", 0, "SamplingRate") })
                    assertEquals("Hz", withMediaDescriptor(file) { plugin.getDetail(it, file.name, "audio", 0, "SamplingRate", "MEASURE") }.trim())
                    assertEquals("Sampling rate", withMediaDescriptor(file) { plugin.getDetail(it, file.name, "audio", 0, "SamplingRate", "NAME_TEXT") })
                    assertEquals("", withMediaDescriptor(file) { plugin.get(it, file.name, "audio", 1, "Format") })
                }
                for ((number, kind) in listOf(-1 to "TEXT", 0 to "MAX", 0 to "COUNT")) {
                    val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                    try {
                        val failure = runCatching { plugin.getDetail(descriptor, file.name, "audio", number, "Format", kind) }.exceptionOrNull()
                        assertTrue("Invalid query accepted: $failure", failure is IllegalArgumentException)
                        assertFalse("Invalid query retained its FD", descriptor.fileDescriptor.valid())
                    } finally { runCatching { descriptor.close() } }
                }
            } finally { file.delete() }
        }
    }

    @Test
    fun multipleAudioTracksCanBeCountedAndQueriedIndependently() {
        val file = File(context.cacheDir, "mediainfo-two-audio.mka")
        InstrumentationRegistry.getInstrumentation().context.assets.open(file.name).use { input ->
            file.outputStream().use { input.copyTo(it) }
        }
        try {
            withBoundPlugin { plugin ->
                repeat(2) {
                    assertEquals(2, withMediaDescriptor(file) { plugin.countGet(it, file.name, "audio") })
                    assertEquals("8000", withMediaDescriptor(file) { plugin.get(it, file.name, "audio", 0, "SamplingRate") })
                    assertEquals("16000", withMediaDescriptor(file) { plugin.get(it, file.name, "audio", 1, "SamplingRate") })
                    assertEquals("Hz", withMediaDescriptor(file) { plugin.getDetail(it, file.name, "audio", 1, "SamplingRate", "MEASURE") }.trim())
                    assertEquals("", withMediaDescriptor(file) { plugin.get(it, file.name, "audio", 2, "Format") })
                }
            }
        } finally { file.delete() }
    }

    @Test
    fun nativeBridgeReportsPinnedEngineAndPreservesUnicodePaths() {
        val mediaInfo = MediaInfo()
        val engineVersion = mediaInfo.getMIOption("Info_Version")
        val outputBeforeEvaluation = mediaInfo.getMIOption("Output_Get")
        val completeBeforeEvaluation = mediaInfo.getMIOption("Complete_Get")
        val upstreamLock = context.assets.open("mediainfo-upstream.lock.json")
            .bufferedReader()
            .use { reader -> JSONObject(reader.readText()) }
        val lockedTag = upstreamLock
            .getJSONObject("sources")
            .getJSONObject("mediaInfoLib")
            .getString("tag")
        assertTrue("Invalid source-lock tag: $lockedTag", Regex("^v\\d+(?:\\.\\d+){1,2}$").matches(lockedTag))
        assertTrue(
            "Engine version $engineVersion does not match the packaged source lock $lockedTag",
            engineVersion.contains(lockedTag.removePrefix("v")),
        )

        val mediaFile = File(context.cacheDir, "mediainfo-媒体-🎵.wav")
            .apply { writeBytes(createWaveBytes()) }
        try {
            val report = mediaInfo.getMI(mediaFile.absolutePath)
            assertTrue("Unicode path was not preserved in the report", report.contains(mediaFile.absolutePath))
            assertTrue("MediaInfo report has no Audio section", report.contains("Audio"))

            val nativeJson = JSONObject(mediaInfo.getMIJson(mediaFile.absolutePath))
            val creatingLibrary = nativeJson.getJSONObject("creatingLibrary")
            assertEquals("MediaInfoLib", creatingLibrary.getString("name"))
            assertTrue(
                "Native JSON engine version does not match Info_Version",
                engineVersion.contains(creatingLibrary.getString("version")),
            )
            val tracks = nativeJson.getJSONObject("media").getJSONArray("track")
            assertTrue(
                "Native JSON has no General track",
                (0 until tracks.length()).any { index ->
                    tracks.getJSONObject(index).getString("@type") == "General"
                },
            )
            assertTrue(
                "Native JSON has no Audio track",
                (0 until tracks.length()).any { index ->
                    tracks.getJSONObject(index).getString("@type") == "Audio"
                },
            )

            val reportAfterJson = mediaInfo.getMI(mediaFile.absolutePath)
            assertTrue("Native JSON leaked into the text report", reportAfterJson.startsWith("File"))
            assertTrue("Text report lost its Audio section after native JSON", reportAfterJson.contains("Audio"))
            assertEquals(outputBeforeEvaluation, mediaInfo.getMIOption("Output_Get"))
            assertEquals(completeBeforeEvaluation, mediaInfo.getMIOption("Complete_Get"))

            val canceledMediaInfo = MediaInfo().apply { cancel() }
            val canceledAt = android.os.SystemClock.elapsedRealtime()
            val canceledReport = canceledMediaInfo.getMI(mediaFile.absolutePath)
            val cancellationMillis = android.os.SystemClock.elapsedRealtime() - canceledAt
            assertTrue("JNI did not preserve the cooperative cancellation marker", canceledReport.contains("terminated"))
            assertTrue("Pre-canceled JNI parsing was not prompt: ${cancellationMillis}ms", cancellationMillis < 2_000)
            assertEquals(
                "Canceled native JSON must not return an invalid partial document",
                "",
                canceledMediaInfo.getMIJson(mediaFile.absolutePath),
            )
        } finally {
            mediaFile.delete()
        }
    }

    @Test
    fun nativeJsonOutputIsIsolatedFromConcurrentTextReports() {
        val mediaFile = createWaveFile()
        try {
            val start = CountDownLatch(1)
            val complete = CountDownLatch(2)
            val failure = AtomicReference<Throwable?>()

            fun launch(name: String, block: () -> Unit) = Thread {
                try {
                    check(start.await(5, TimeUnit.SECONDS)) { "Timed out waiting for concurrent JNI start" }
                    repeat(8) { block() }
                } catch (error: Throwable) {
                    failure.compareAndSet(null, error)
                } finally {
                    complete.countDown()
                }
            }.apply {
                this.name = name
                start()
            }

            val jsonThread = launch("mediainfo-native-json-test") {
                val json = JSONObject(MediaInfo().getMIJson(mediaFile.absolutePath))
                check(json.getJSONObject("media").getJSONArray("track").length() >= 2) {
                    "Native JSON did not contain the expected tracks"
                }
            }
            val textThread = launch("mediainfo-text-inform-test") {
                val report = MediaInfo().getMI(mediaFile.absolutePath)
                check(report.startsWith("File") && report.contains("Audio")) {
                    "Text Inform was contaminated by the native JSON output mode"
                }
            }

            start.countDown()
            assertTrue("Concurrent JNI validation timed out", complete.await(30, TimeUnit.SECONDS))
            jsonThread.join(1_000)
            textThread.join(1_000)
            failure.get()?.let { throw AssertionError("Concurrent native output validation failed", it) }
        } finally {
            mediaFile.delete()
        }
    }

    @Test
    fun discoveryBindingAndAllBinderMethodsRoundTrip() {
        withBoundPlugin { plugin ->
            assertRuntimeInfo(plugin)

            val mediaFile = createWaveFile()
            try {
                assertRegularDescriptorCanBeParsedDirectly(mediaFile)

                val inform = withMediaDescriptor(mediaFile) { descriptor ->
                    plugin.inform(descriptor, mediaFile.name)
                }
                assertTrue("MediaInfo inform report is empty", inform.isNotBlank())
                assertTrue("MediaInfo inform report has no General section", inform.contains("General"))
                assertTrue("MediaInfo inform report has no Audio section", inform.contains("Audio"))
                assertTrue("Report lost the caller's file name: $inform", inform.contains(" : ${mediaFile.name}\r\n"))
                assertFalse("Report exposed a descriptor path: $inform", inform.contains("/proc/self/fd/"))
                val cachedInform = withMediaDescriptor(mediaFile) { descriptor ->
                    plugin.inform(descriptor, mediaFile.name)
                }
                assertEquals(inform, cachedInform)

                val format = withMediaDescriptor(mediaFile) { descriptor ->
                    plugin.get(descriptor, mediaFile.name, "audio", 0, "Format")
                }
                assertTrue("Unexpected audio format: $format", format.contains("PCM", ignoreCase = true))

                val options = Bundle().apply {
                    putBoolean(MediainfoOptionKeys.INCLUDE_INFORM, false)
                    putBoolean(MediainfoOptionKeys.INCLUDE_SECTIONS, true)
                }
                val snapshot = withMediaDescriptor(mediaFile) { descriptor ->
                    JSONObject(plugin.snapshot(descriptor, mediaFile.name, options))
                }
                assertEquals("autojs6-plugin-mediainfo-snapshot-v1", snapshot.getString("schema"))
                assertEquals(mediaFile.name, snapshot.getString("fileName"))
                assertEquals(mediaFile.length(), snapshot.getLong("sizeBytes"))
                assertEquals("", snapshot.getString("inform"))
                val sections = snapshot.getJSONObject("sections")
                assertTrue("Snapshot has no General section", sections.getJSONArray("general").length() > 0)
                assertTrue("Snapshot has no Audio section", sections.getJSONArray("audio").length() > 0)
                assertTrue(
                    "Snapshot audio format is not PCM",
                    sections.getJSONArray("audio")
                        .getJSONObject(0)
                        .getString("format")
                        .contains("PCM", ignoreCase = true),
                )

                val v2Options = Bundle(options).apply {
                    putString(
                        MediainfoOptionKeys.SCHEMA,
                        MediainfoSnapshotSchemas.V2,
                    )
                }
                val v2SnapshotText = withMediaDescriptor(mediaFile) { descriptor ->
                    plugin.snapshot(descriptor, mediaFile.name, v2Options)
                }
                val v2Snapshot = JSONObject(v2SnapshotText)
                assertEquals(MediainfoSnapshotSchemas.V2, v2Snapshot.getString("schema"))
                assertFalse("snapshot-v2 leaked the v1 fileName field", v2Snapshot.has("fileName"))
                assertFalse("snapshot-v2 leaked the v1 sections field", v2Snapshot.has("sections"))
                assertEquals(mediaFile.name, v2Snapshot.getJSONObject("file").getString("name"))
                assertEquals(mediaFile.length(), v2Snapshot.getJSONObject("file").getLong("sizeBytes"))
                assertEquals("", v2Snapshot.getString("inform"))
                assertEquals("MediaInfoLib", v2Snapshot.getJSONObject("engine").getString("name"))
                assertTrue(v2Snapshot.getJSONObject("engine").getString("version").isNotBlank())
                val tracks = v2Snapshot.getJSONObject("tracks")
                assertTrue("snapshot-v2 has no General track", tracks.getJSONArray("general").length() > 0)
                val audioTracks = tracks.getJSONArray("audio")
                assertTrue("snapshot-v2 has no Audio track", audioTracks.length() > 0)
                assertTrue(
                    "snapshot-v2 audio format is not PCM",
                    audioTracks.getJSONObject(0)
                        .getJSONObject("fields")
                        .getString("Format")
                        .contains("PCM", ignoreCase = true),
                )
                val cachedV2Snapshot = withMediaDescriptor(mediaFile) { descriptor ->
                    plugin.snapshot(descriptor, mediaFile.name, v2Options)
                }
                assertEquals(v2SnapshotText, cachedV2Snapshot)
            } finally {
                mediaFile.delete()
            }
        }
    }

    @Test
    fun nonSeekablePipeFallsBackWithoutLeakingTemporaryFiles() {
        val temporaryFilesBefore = mediaTempFileNames()
        withBoundPlugin { plugin ->
            val (readSide, writeSide) = ParcelFileDescriptor.createPipe()
            assertNull("A pipe must not be treated as a direct media source", MediaInputAccess.directSource(readSide))

            val writerFailure = AtomicReference<Throwable?>()
            val writer = Thread {
                try {
                    ParcelFileDescriptor.AutoCloseOutputStream(writeSide).use { output ->
                        output.write(createWaveBytes())
                    }
                } catch (throwable: Throwable) {
                    writerFailure.set(throwable)
                }
            }.apply {
                name = "mediainfo-test-pipe-writer"
                start()
            }

            val inform = try {
                plugin.inform(readSide, "mediainfo-pipe.wav")
            } finally {
                readSide.close()
                writer.join(10_000)
            }
            assertFalse("Pipe writer did not finish", writer.isAlive)
            writerFailure.get()?.let { throw AssertionError("Pipe writer failed", it) }
            assertTrue("Fallback inform report is empty", inform.isNotBlank())
            assertTrue("Fallback report has no Audio section", inform.contains("Audio"))
            assertTrue("Fallback report lost the source name: $inform", inform.contains(" : mediainfo-pipe.wav\r\n"))
            assertFalse("Fallback report exposed a temporary path: $inform", inform.contains(MediaInputAccess.TEMP_FILE_PREFIX))
        }
        assertEquals(temporaryFilesBefore, mediaTempFileNames())
    }

    @Test
    fun descriptorThatCannotBeReopenedFallsBackToPrivateCopy() {
        val resolver = context.contentResolver
        val uri = Uri.parse("content://$FOREIGN_FILE_AUTHORITY/$FOREIGN_FILE_NAME")
        requireNotNull(resolver.openOutputStream(uri, "wt")) { "The foreign file provider is unavailable" }
            .use { it.write(createWaveBytes()) }
        try {
            // Like a file in the host's private directory: the descriptor is readable and passes the
            // direct-source checks, but its /proc/self/fd path cannot be opened by this process.
            withForeignDescriptor(uri) { descriptor ->
                val source = MediaInputAccess.directSource(descriptor, FOREIGN_FILE_NAME)
                assumeTrue("This device does not offer the foreign descriptor as a direct source", source != null)
                val reopenError = runCatching {
                    Os.close(Os.open(requireNotNull(source).path, OsConstants.O_RDONLY, 0))
                }.exceptionOrNull()
                assumeTrue(
                    "This device lets the plugin reopen another app's private file: $reopenError",
                    reopenError is ErrnoException,
                )
            }

            val temporaryFilesBefore = mediaTempFileNames()
            withBoundPlugin { plugin ->
                repeat(2) {
                    val inform = withForeignDescriptor(uri) { plugin.inform(it, FOREIGN_FILE_NAME) }
                    assertTrue("Unreadable direct source was not parsed from a private copy: $inform", inform.contains("Audio"))
                    assertTrue("Report lost the caller's file name: $inform", inform.contains(" : $FOREIGN_FILE_NAME\r\n"))
                    assertFalse("Report exposed a temporary path: $inform", inform.contains(MediaInputAccess.TEMP_FILE_PREFIX))

                    assertEquals("8000", withForeignDescriptor(uri) { plugin.get(it, FOREIGN_FILE_NAME, "audio", 0, "SamplingRate") })
                    assertEquals("Wave", withForeignDescriptor(uri) { plugin.get(it, FOREIGN_FILE_NAME, "general", 0, "Format") })
                    assertEquals(
                        "Hz",
                        withForeignDescriptor(uri) {
                            plugin.getDetail(it, FOREIGN_FILE_NAME, "audio", 0, "SamplingRate", "MEASURE")
                        }.trim(),
                    )
                    assertEquals(1, withForeignDescriptor(uri) { plugin.countGet(it, FOREIGN_FILE_NAME, "audio") })

                    val options = Bundle().apply {
                        putBoolean(MediainfoOptionKeys.INCLUDE_INFORM, true)
                        putBoolean(MediainfoOptionKeys.INCLUDE_SECTIONS, true)
                    }
                    val v1Snapshot = withForeignDescriptor(uri) { JSONObject(plugin.snapshot(it, FOREIGN_FILE_NAME, options)) }
                    assertTrue("snapshot-v1 has no Audio report", v1Snapshot.getString("inform").contains("Audio"))
                    assertTrue(
                        "snapshot-v1 audio format is not PCM",
                        v1Snapshot.getJSONObject("sections").getJSONArray("audio").getJSONObject(0)
                            .getString("format").contains("PCM", ignoreCase = true),
                    )

                    val v2Options = Bundle(options).apply {
                        putString(MediainfoOptionKeys.SCHEMA, MediainfoSnapshotSchemas.V2)
                    }
                    val v2Snapshot = withForeignDescriptor(uri) { JSONObject(plugin.snapshot(it, FOREIGN_FILE_NAME, v2Options)) }
                    assertTrue("snapshot-v2 has no Audio report", v2Snapshot.getString("inform").contains("Audio"))
                    assertTrue(
                        "snapshot-v2 audio format is not PCM",
                        v2Snapshot.getJSONObject("tracks").getJSONArray("audio").getJSONObject(0)
                            .getJSONObject("fields").getString("Format").contains("PCM", ignoreCase = true),
                    )
                }
            }
            assertEquals(temporaryFilesBefore, mediaTempFileNames())
        } finally {
            resolver.delete(uri, null, null)
        }
    }

    @Test
    fun invalidStreamKindClosesTheServiceOwnedDescriptor() {
        withBoundPlugin { plugin ->
            val mediaFile = createWaveFile()
            try {
                val descriptor = ParcelFileDescriptor.open(mediaFile, ParcelFileDescriptor.MODE_READ_ONLY)
                try {
                    val failure = runCatching {
                        plugin.get(descriptor, mediaFile.name, "not-a-stream", 0, "Format")
                    }.exceptionOrNull()
                    assertTrue(
                        "Invalid stream kind did not produce the expected error: $failure",
                        failure is IllegalArgumentException &&
                            failure.message.orEmpty().contains("not-a-stream"),
                    )
                    assertFalse(
                        "The service retained its descriptor after request validation failed",
                        descriptor.fileDescriptor.valid(),
                    )
                } finally {
                    runCatching { descriptor.close() }
                }
            } finally {
                mediaFile.delete()
            }
        }
    }

    @Test
    fun unsupportedSnapshotSchemaClosesTheServiceOwnedDescriptor() {
        withBoundPlugin { plugin ->
            val mediaFile = createWaveFile()
            try {
                val descriptor = ParcelFileDescriptor.open(mediaFile, ParcelFileDescriptor.MODE_READ_ONLY)
                try {
                    val failure = runCatching {
                        plugin.snapshot(
                            descriptor,
                            mediaFile.name,
                            Bundle().apply {
                                putString(MediainfoOptionKeys.SCHEMA, "snapshot-latest")
                            },
                        )
                    }.exceptionOrNull()
                    assertTrue(
                        "Unsupported snapshot schema did not produce the expected error: $failure",
                        failure is IllegalArgumentException &&
                            failure.message.orEmpty().contains("snapshot-latest"),
                    )
                    assertFalse(
                        "The service retained its descriptor after snapshot validation failed",
                        descriptor.fileDescriptor.valid(),
                    )
                } finally {
                    runCatching { descriptor.close() }
                }
            } finally {
                mediaFile.delete()
            }
        }
    }

    private fun assertRuntimeInfo(plugin: IMediainfoPlugin) {
        val info = plugin.info
        assertEquals(MediainfoPluginIds.ID, info.id)
        assertEquals(MediainfoPluginIds.ENGINE, info.engine)
        assertEquals(MediainfoPluginIds.VARIANT_DEFAULT, info.variant)
        val installedVersionName = context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName
            .orEmpty()
        assertEquals(installedVersionName, info.versionName)
        assertTrue(info.name?.isNotBlank() == true)
        assertTrue(info.description?.isNotBlank() == true)

        val processAbis = if (android.os.Process.is64Bit()) {
            Build.SUPPORTED_64_BIT_ABIS
        } else {
            Build.SUPPORTED_32_BIT_ABIS
        }
        val knownAbis = setOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
        val expectedAbi = processAbis.first { it in knownAbis }
        assertTrue(
            "Plugin APK does not advertise the current process ABI $expectedAbi: " +
                info.supportedAbis.orEmpty().contentToString(),
            expectedAbi in info.supportedAbis.orEmpty(),
        )

        val capabilities = requireNotNull(info.capabilities) { "Plugin capabilities are missing" }
        assertEquals(3923, capabilities.getInt(PluginCapabilityKeys.REQUIRES_HOST_VERSION))
        assertArrayEquals(
            MediainfoSnapshotSchemas.VALUES.toTypedArray(),
            capabilities.getStringArray(MediainfoPluginCapabilityKeys.SNAPSHOT_SCHEMAS),
        )
        assertEquals(
            MediainfoSnapshotSchemas.V1,
            capabilities.getString(MediainfoPluginCapabilityKeys.DEFAULT_SNAPSHOT_SCHEMA),
        )
        assertEquals(
            MediaInfo().getMIOption("Info_Version").trim(),
            capabilities.getString(MediainfoPluginCapabilityKeys.ENGINE_VERSION),
        )
    }

    private fun withBoundPlugin(block: (IMediainfoPlugin) -> Unit) {
        val discoveryIntent = Intent(ACTION_MEDIAINFO)
            .addCategory(CATEGORY_MEDIAINFO)
            .setPackage(context.packageName)
        @Suppress("DEPRECATION")
        val matches = context.packageManager.queryIntentServices(discoveryIntent, 0)
        assertEquals("MediaInfo discovery must resolve exactly one service", 1, matches.size)

        val serviceInfo = matches.single().serviceInfo
        val explicitIntent = Intent(discoveryIntent).setComponent(
            ComponentName(serviceInfo.packageName, serviceInfo.name),
        )
        val latch = CountDownLatch(1)
        val binder = AtomicReference<IBinder?>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                binder.set(service)
                latch.countDown()
            }

            override fun onServiceDisconnected(name: ComponentName?) = Unit

            override fun onNullBinding(name: ComponentName?) {
                latch.countDown()
            }

            override fun onBindingDied(name: ComponentName?) {
                latch.countDown()
            }
        }

        assertTrue(
            "Unable to bind the discovered MediaInfo service",
            context.bindService(explicitIntent, connection, Context.BIND_AUTO_CREATE),
        )
        try {
            assertTrue("Timed out binding the MediaInfo service", latch.await(15, TimeUnit.SECONDS))
            val rawBinder = binder.get()
            assertNotNull("MediaInfo service returned a null Binder", rawBinder)
            block(IMediainfoPlugin.Stub.asInterface(rawBinder))
        } finally {
            context.unbindService(connection)
        }
    }

    private fun assertRegularDescriptorCanBeParsedDirectly(file: File) {
        withMediaDescriptor(file) { descriptor ->
            val source = requireNotNull(MediaInputAccess.directSource(descriptor, file.name)) {
                "A regular file descriptor should expose a direct source"
            }
            assertEquals(MediaInputKind.DIRECT_DESCRIPTOR, source.kind)
            assertEquals(file.length(), source.sizeBytes)
            assertTrue(source.path.startsWith("/proc/self/fd/"))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                assertEquals(file.name, requireNotNull(source.cacheIdentity).displayName)
            } else {
                assertNull("API 24-26 must not synthesize an incomplete file identity", source.cacheIdentity)
            }
            assertTrue(MediaInfo().getMI(source.path).contains("Audio"))
        }
    }

    private fun createWaveFile(): File =
        File(context.cacheDir, "mediainfo-service-roundtrip.wav").apply { writeBytes(createWaveBytes()) }

    private fun createWaveBytes(): ByteArray {
        val sampleRate = 8_000
        val sampleCount = 800
        val channelCount = 1
        val bitsPerSample = 16
        val blockAlign = channelCount * bitsPerSample / 8
        val dataSize = sampleCount * blockAlign
        val bytes = ByteBuffer.allocate(44 + dataSize).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1)
            putShort(channelCount.toShort())
            putInt(sampleRate)
            putInt(sampleRate * blockAlign)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
            repeat(sampleCount) { putShort(0) }
        }.array()
        return bytes
    }

    private fun mediaTempFileNames(): Set<String> = context.cacheDir
        .listFiles { _, name -> name.startsWith(MediaInputAccess.TEMP_FILE_PREFIX) }
        .orEmpty()
        .mapTo(mutableSetOf()) { it.name }

    private fun <T> withMediaDescriptor(file: File, block: (ParcelFileDescriptor) -> T): T =
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use(block)

    private fun <T> withForeignDescriptor(uri: Uri, block: (ParcelFileDescriptor) -> T): T =
        requireNotNull(context.contentResolver.openFileDescriptor(uri, "r")) { "No descriptor for $uri" }.use(block)

    private companion object {
        const val ACTION_MEDIAINFO = "org.autojs.plugin.MEDIAINFO"
        const val CATEGORY_MEDIAINFO = "mediainfo"

        /** Provider of the test APK, see ForeignPrivateFileProvider and app/src/androidTest/AndroidManifest.xml. */
        const val FOREIGN_FILE_AUTHORITY = "io.github.supermonster003.autojs6.plugin.mediainfo.test.foreign"
        const val FOREIGN_FILE_NAME = "foreign-private.wav"
    }
}
