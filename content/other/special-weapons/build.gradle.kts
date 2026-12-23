plugins {
    id("base-conventions")
    id("game-cache-test-conventions")
    id("integration-test-suite")
}

dependencies {
    implementation(projects.api.combat.combatManager)
    implementation(projects.api.mechanics.toxins)
    implementation(projects.api.repo)
    implementation(projects.api.spells)
    implementation(projects.api.weapons)

    integrationImplementation(libs.mockk)
    integrationImplementation(projects.api.combat.combatCommons)
    integrationImplementation(projects.api.combat.combatManager)
    integrationImplementation(projects.api.objCharges)
    integrationImplementation(projects.api.player)
    integrationImplementation(projects.api.repo)
    integrationImplementation(projects.api.weapons)
    integrationImplementation(projects.engine.game)
    integrationImplementation(projects.engine.map)
}
