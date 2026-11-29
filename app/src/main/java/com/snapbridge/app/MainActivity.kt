package com.snapbridge.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.view.ViewStub
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.snap.camerakit.Session
import com.snap.camerakit.invoke
import com.snap.camerakit.support.camerax.CameraXImageProcessorSource

class MainActivity : AppCompatActivity() {

    private var cameraKitSession: Session? = null
    private var imageProcessorSource: CameraXImageProcessorSource? = null

    private lateinit var statusText: TextView
    private lateinit var previewHint: TextView
    private lateinit var lensButtons: LinearLayout

    private val cameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) startCameraKit()
            else setStatus("Camera permission is required to use SnapBridge.")
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        previewHint = findViewById(R.id.previewHint)
        lensButtons = findViewById(R.id.lensButtons)

        if (BuildConfig.CAMERA_KIT_API_TOKEN.isBlank() ||
            BuildConfig.CAMERA_KIT_API_TOKEN == "PASTE_YOUR_API_TOKEN_HERE") {
            setStatus("Setup needed: add your Snap Camera Kit API token in gradle.properties.")
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) {
            startCameraKit()
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCameraKit() {
        if (cameraKitSession != null) return

        if (BuildConfig.CAMERA_KIT_API_TOKEN.isBlank() ||
            BuildConfig.CAMERA_KIT_API_TOKEN == "PASTE_YOUR_API_TOKEN_HERE") {
            setStatus("Missing Snap API token. Add it to gradle.properties, then rebuild.")
            return
        }

        try {
            setStatus("Starting Snap Camera Kit…")
            val stub = findViewById<ViewStub>(R.id.camera_kit_stub)
            previewHint.visibility = View.GONE

            val source = CameraXImageProcessorSource(
                context = this,
                lifecycleOwner = this
            )
            imageProcessorSource = source
            source.startPreview(true)
            source.startPreview(true)

            val session = Session(context = this) {
                apiToken(BuildConfig.CAMERA_KIT_API_TOKEN)
                imageProcessorSource(source)
                attachTo(stub)
            }
            cameraKitSession = session

            setupLensButtons()
            setStatus("Camera Kit ready. Choose a lens below.")
        } catch (error: Exception) {
            previewHint.visibility = View.VISIBLE
            setStatus("Camera Kit error: ${error.message ?: error.javaClass.simpleName}")
        }
    }

    private fun setupLensButtons() {
        lensButtons.removeAllViews()

        val groupId = BuildConfig.LENS_GROUP_ID.trim()
        val lensIds = BuildConfig.LENS_IDS
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (groupId.isBlank() || lensIds.isEmpty()) {
            setStatus("Camera preview is ready. Add Lens Group ID and Lens IDs to load filters.")
            return
        }

        lensIds.forEachIndexed { index, lensId ->
            val button = Button(this).apply {
                text = "Lens ${index + 1}"
                isAllCaps = false
                setOnClickListener { applyLens(lensId, groupId, index + 1) }
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = dp(8)
            }
            lensButtons.addView(button, params)
        }
    }

    private fun applyLens(lensId: String, groupId: String, number: Int) {
        val session = cameraKitSession ?: run {
            setStatus("Camera Kit is not running.")
            return
        }

        setStatus("Loading Lens $number…")
        session.lenses.repository.observe(
            com.snap.camerakit.lenses.LensesComponent.Repository.QueryCriteria.ById(
                lensId,
                groupId
            )
        ) { result ->
            result.whenHasFirst { requestedLens ->
                session.lenses.processor.apply(requestedLens)
                runOnUiThread { setStatus("Lens $number applied.") }
            }
        }
    }

    private fun setStatus(message: String) {
        if (::statusText.isInitialized) statusText.text = message
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        cameraKitSession?.close()
        cameraKitSession = null
        imageProcessorSource = null
        super.onDestroy()
    }
}
