package com.birliigant.flavor_study

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val environmentFlavor = EnvironmentFlavor().describe()
        val channelFlavor = ChannelFlavor().describe()

        findViewById<TextView>(R.id.variantSummary).text = buildString {
            appendLine(getString(R.string.variant_line, BuildConfig.FLAVOR))
            appendLine(getString(R.string.build_type_line, BuildConfig.BUILD_TYPE))
            appendLine(getString(R.string.application_id_line, BuildConfig.APPLICATION_ID))
            append(getString(R.string.dimension_line, BuildConfig.ENVIRONMENT_NAME, BuildConfig.CHANNEL_NAME))
        }
        findViewById<TextView>(R.id.environmentBody).text = environmentFlavor.render(this)
        findViewById<TextView>(R.id.channelBody).text = channelFlavor.render(this)
        findViewById<TextView>(R.id.resourceBody).text = getString(R.string.resource_owner_message)
        findViewById<TextView>(R.id.environmentBadge).text = getString(R.string.environment_visual_badge)
        findViewById<TextView>(R.id.heroMessage).text = getString(R.string.environment_visual_message)
        findViewById<TextView>(R.id.channelChip).text = getString(R.string.channel_visual_badge)
        findViewById<TextView>(R.id.sceneCaption).text = getString(R.string.channel_visual_caption)
    }
}
