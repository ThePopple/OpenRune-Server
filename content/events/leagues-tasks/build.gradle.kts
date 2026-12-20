plugins {
    id("base-conventions")
    id("integration-test-suite")
}

dependencies {
    implementation(projects.api.pluginCommons)
    implementation(projects.content.events.leaguesTasks.leaguesTasksPack)
    implementation(projects.api.spellsAutocast)
    implementation(projects.api.dropTablePlugin)
    implementation(projects.api.specials)
    implementation(projects.api.weapons)
    implementation(projects.content.interfaces.bank)
    implementation(projects.content.interfaces.collectionLog)
    implementation(projects.content.interfaces.journalTab)
    implementation(projects.content.interfaces.screenHighlight)
    implementation(projects.content.other.treasureTrails)
    implementation(projects.content.skills.farming)
    implementation(projects.content.skills.magic.spellTeleports)
    implementation(projects.content.skills.slayer)
    implementation(projects.content.skills.thieving)
    implementation(libs.jackson.databind)
    implementation(libs.jackson.dataformat.toml)
    implementation(libs.jackson.module.kotlin)
    integrationImplementation(projects.api.death)
    integrationImplementation(projects.api.generated)
    integrationImplementation(projects.api.hitPlugin)
    integrationImplementation(projects.content.skills.farming)
}
