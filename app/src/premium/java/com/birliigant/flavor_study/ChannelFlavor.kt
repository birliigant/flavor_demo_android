package com.birliigant.flavor_study

class ChannelFlavor {
    fun describe(): FlavorDescriptor {
        return FlavorDescriptor(
            sourceSet = "src/premium/java",
            name = "Premium channel",
            endpoint = "Launches with paid-feature defaults",
            note = "This class shadows the free ChannelFlavor implementation.",
        )
    }
}
