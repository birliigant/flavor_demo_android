package com.birliigant.flavor_study

import android.content.Context

data class FlavorDescriptor(
    val sourceSet: String,
    val name: String,
    val endpoint: String,
    val note: String,
)

fun FlavorDescriptor.render(context: Context): String {
    return listOf(
        context.getString(R.string.field_source_line, sourceSet),
        context.getString(R.string.field_name_line, name),
        context.getString(R.string.field_endpoint_line, endpoint),
        context.getString(R.string.field_note_line, note),
    ).joinToString(separator = "\n")
}
