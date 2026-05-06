package com.birliigant.flavor_study

class EnvironmentFlavor {
    fun describe(): FlavorDescriptor {
        return FlavorDescriptor(
            sourceSet = "src/prod/java",
            name = "Production",
            endpoint = "https://api.example.com",
            note = "This class shadows the dev EnvironmentFlavor implementation.",
        )
    }
}
