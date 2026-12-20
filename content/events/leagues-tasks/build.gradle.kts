plugins {
    id("base-conventions")
    id("integration-test-suite")
}

dependencies {
    implementation(projects.api.pluginCommons)
    implementation(projects.content.events.leaguesTasks.leaguesTasksPack)
    implementation(projects.api.dropTablePlugin)
    implementation(projects.content.interfaces.bank)
    implementation(projects.content.interfaces.collectionLog)
    implementation(projects.content.interfaces.journalTab)
    implementation(projects.content.interfaces.screenHighlight)
    implementation(projects.content.other.treasureTrails)
    implementation(libs.jackson.databind)
    implementation(libs.jackson.dataformat.toml)
    implementation(libs.jackson.module.kotlin)
    integrationImplementation(projects.api.generated)
}
