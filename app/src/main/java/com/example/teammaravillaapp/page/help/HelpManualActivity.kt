package com.example.teammaravillaapp.page.help

import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.activity.ComponentActivity
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.teammaravillaapp.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HelpManualActivity : ComponentActivity() {

    private var pageCount = 0
    private var renderJob: Job? = null
    private var currentPage = 0

    private lateinit var imageView: ImageView
    private lateinit var btnPrev: Button
    private lateinit var btnNext: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        actionBar?.hide()

        currentPage = savedInstanceState?.getInt("manualPage") ?: 0

        imageView = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val scrollView = ScrollView(this).apply {
            setPadding(0, 24, 0, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            addView(imageView)
        }

        btnPrev = Button(this).apply {
            text = getString(R.string.manual_previous)
            setOnClickListener {
                if (currentPage > 0) {
                    currentPage--
                    showPage(currentPage)
                }
            }
        }

        btnNext = Button(this).apply {
            text = getString(R.string.manual_next)
            setOnClickListener {
                if (currentPage < pageCount - 1) {
                    currentPage++
                    showPage(currentPage)
                }
            }
        }

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            addView(btnPrev, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(btnNext, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )

            addView(scrollView)
            addView(buttonRow)
        }

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { view, insets ->
            val safeArea = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(safeArea.left, safeArea.top, safeArea.right, safeArea.bottom)
            insets
        }

        setContentView(rootLayout)
        ViewCompat.requestApplyInsets(rootLayout)

        showPage(currentPage)
    }

    private fun showPage(index: Int) {
        renderJob?.cancel()
        btnPrev.isEnabled = false
        btnNext.isEnabled = false
        renderJob = lifecycleScope.launch {
            var rendered: ManualPdf.Page? = null
            try {
                withContext(Dispatchers.IO) { rendered = ManualPdf.render(applicationContext, index) }
                val page = requireNotNull(rendered)
                imageView.setImageBitmap(page.bitmap)
                currentPage = page.index
                pageCount = page.count
                rendered = null
                btnPrev.isEnabled = currentPage > 0
                btnNext.isEnabled = currentPage < pageCount - 1
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                Toast.makeText(this@HelpManualActivity, R.string.manual_load_failed, Toast.LENGTH_LONG).show()
            } finally {
                // Only an unpublished bitmap can be explicitly recycled safely.
                rendered?.bitmap?.recycle()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("manualPage", currentPage)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        renderJob?.cancel()
        imageView.setImageDrawable(null)
        super.onDestroy()
    }
}
