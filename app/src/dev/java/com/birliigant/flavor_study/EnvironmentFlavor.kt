package com.birliigant.flavor_study

class EnvironmentFlavor {
    fun describe(): FlavorDescriptor {
        return FlavorDescriptor(
            sourceSet = "src/dev/java",
            name = "Development",
            endpoint = "https://dev-api.example.internal",
            note = "This class shadows the prod EnvironmentFlavor implementation.",
        )
    }
}
