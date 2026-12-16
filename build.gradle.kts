import nl.littlerobots.vcu.plugin.resolver.ModuleVersionCandidate
import nl.littlerobots.vcu.plugin.resolver.ModuleVersionSelector
import nl.littlerobots.vcu.plugin.resolver.VersionSelectors

plugins {
    alias(libs.plugins.version.catalog.update)
}

versionCatalogUpdate {
    versionSelector(object : ModuleVersionSelector {
        override fun select(candidate: ModuleVersionCandidate): Boolean {
            // Don't update major
            if (candidate.currentVersion[0] != candidate.candidate.version[0])
                return false

            return VersionSelectors.PREFER_STABLE.select(candidate)
        }
    })
}
