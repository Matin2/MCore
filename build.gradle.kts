import xyz.jpenilla.resourcefactory.bukkit.BukkitPluginYaml.PluginLoadOrder.STARTUP
import xyz.jpenilla.resourcefactory.paper.PaperPluginYaml.Load.BEFORE

plugins {
	java
	alias(libs.plugins.kotlin.jvm)
	alias(libs.plugins.kotlin.serialization)
	alias(libs.plugins.koin)
	alias(libs.plugins.paperweight)
	alias(libs.plugins.resource.factory)
	`maven-publish`
}

group = "com.github.matin2"
version = "1.3.0-dev"

repositories {
	mavenCentral()
	gradlePluginPortal()
	maven("https://repo.papermc.io/repository/maven-public/")
	maven("https://repo.codemc.io/repository/maven-public/")
	maven("https://jitpack.io")
}

koinCompiler { compileSafety = false }

dependencies {
	paperweight.paperDevBundle(libs.versions.paper.get())
	compileOnly(libs.skinsrestorer)
	compileOnly(libs.packetevents)
	api(kotlin("stdlib"))
	api(kotlin("reflect"))
	api(libs.bundles.kotlinx)
	api(libs.koin)
}

paperPluginYaml {
	main = "com.github.matin2.mcore.MCore"
	loader = "com.github.matin2.mcore.MCoreLoader"
	authors.add("Matin3000")
	apiVersion = paperweight.minecraftVersion.get()
	load = STARTUP
	dependencies {
		server("packetevents", load = BEFORE, required = false)
		server("SkinsRestorer", load = BEFORE, required = false)
	}
}

java {
	toolchain.languageVersion.set(JavaLanguageVersion.of(libs.versions.java.get().toInt()))
}

kotlin {
	jvmToolchain(libs.versions.java.get().toInt())
	compilerOptions.freeCompilerArgs.addAll(
		"-Xcompanion-blocks-and-extensions",
		"-Xexplicit-type-arguments",
		"-Xcollection-literals",
		"-Xcontext-sensitive-resolution",
		"-Xname-based-destructuring=complete"
	)
}

publishing.publications.create<MavenPublication>("maven") {
	from(components["java"])
	groupId = "com.github.Matin2"
}
