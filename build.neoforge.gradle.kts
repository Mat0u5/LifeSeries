plugins {
	id("mod-platform")
	id("net.neoforged.moddev")
}

fun isValidVersion(string: String?): Boolean {
	return !string.isNullOrEmpty() && !string.equals("null", ignoreCase = true) && !string.equals("[VERSIONED]", ignoreCase = true)
}

platform {
	loader = "neoforge"
	dependencies {
		required("minecraft") {
			forgeVersionRange = "[${prop("deps.minecraft")}]"
		}
		required("neoforge") {
			forgeVersionRange = "[1,)"
		}
		required("matlib") {
			forgeVersionRange = "[${prop("deps.matlib")},)"
		}
	}
}

neoForge {
	version = property("deps.neoforge") as String
	accessTransformers.from(rootProject.file("src/main/resources/aw/${stonecutter.current.version}.cfg"))
	validateAccessTransformers = true

	runs {
		register("client") {
			client()
			gameDirectory = file("run/")
			ideName = "NeoForge Client (${stonecutter.active?.version})"
			programArgument("--username=Player")
			disableIdeRun()
		}
		register("server") {
			server()
			gameDirectory = file("run/")
			ideName = "NeoForge Server (${stonecutter.active?.version})"
			disableIdeRun()
		}
	}

	mods {
		register(property("mod.id") as String) {
			sourceSet(sourceSets["main"])
		}
	}
	sourceSets["main"].resources.srcDir("${rootDir}/versions/datagen/${stonecutter.current.version.split("-")[0]}/src/main/generated")
}

repositories {
	mavenLocal()
	mavenCentral()
	strictMaven("https://api.modrinth.com/maven", "maven.modrinth") { name = "Modrinth" }
	strictMaven("https://www.cursemaven.com", "curse.maven") { name = "CurseForge" }
	maven ( "https://maven.maxhenkel.de/repository/public")
}

configurations.all {
	resolutionStrategy.cacheDynamicVersionsFor(0, TimeUnit.SECONDS)
}

dependencies {
	implementation(libs.moulberry.mixinconstraints)
	jarJar(libs.moulberry.mixinconstraints)
	compileOnly("maven.modrinth:appleskin:O6Swxqrh")
	if (stonecutter.eval(stonecutter.current.version, "<=1.20.4")) {
		compileOnly("maven.modrinth:entity-model-features:TwUPqq1C")
	}
	else {
		compileOnly("maven.modrinth:entity-model-features:u8G9bycc")
	}
	compileOnly("de.maxhenkel.voicechat:voicechat-api:2.5.27")
	if (isValidVersion(prop("deps.voicechat"))) {
		implementation ("maven.modrinth:simple-voice-chat:${prop("deps.voicechat")}")
	}
	else {
		compileOnly ("maven.modrinth:simple-voice-chat:neoforge-1.20.4-2.5.22")
	}

	if (prop("deps.matlib.local").equals("true", ignoreCase = true)) {
		implementation("net.mat0u5:matlib-neoforge-${prop("deps.minecraft")}:local-+")
	}
	else {
		implementation("maven.modrinth:matlib:neoforge-${prop("deps.matlib")}+${prop("deps.minecraft")}")
	}

	compileOnly("com.google.auto.service:auto-service-annotations:1.1.1")
	annotationProcessor("com.google.auto.service:auto-service:1.1.1")
}

tasks.named("createMinecraftArtifacts") {
	dependsOn(tasks.named("stonecutterGenerate"))
}
