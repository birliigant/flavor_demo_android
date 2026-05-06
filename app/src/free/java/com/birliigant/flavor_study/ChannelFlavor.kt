package com.birliigant.flavor_study

class ChannelFlavor {
    fun describe(): FlavorDescriptor {
        return FlavorDescriptor(
            sourceSet = "src/free/java",
            name = "Free channel",
            endpoint = "Launches with ad-supported defaults",
            note = "This class shadows the premium ChannelFlavor implementation.",
        )
    }
}
