plugins {
    id("net.fabricmc.fabric-loom") version "1.14-SNAPSHOT"
    `maven-publish`
}

group = "dev.lumenmc"
version = "${property("mod.version")}+${property("deps.minecraft")}"
base.archivesName = "lumenautoshulker"

repositories {
    mavenCentral()
    maven("https://maven.terraformersmc.com/releases/") {
        content { includeGroupAndSubgroups("com.terraformersmc") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${property("deps.minecraft")}")
    implementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")
    compileOnly("com.terraformersmc:modmenu:${property("deps.modmenu")}")
    // LumenUI: shared GUI library (client only, optional). Release jar in libs/, not committed.
    compileOnly(files("libs/lumenui-${property("deps.lumenui")}+${property("deps.minecraft")}.jar"))
    localRuntime(files("libs/lumenui-${property("deps.lumenui")}+${property("deps.minecraft")}.jar"))
    // LumenBackpacks: optional server-side API (backpack shulkers). Release jar in libs/, not committed. Only logic/BackpackShulkers touches it.
    compileOnly(files("libs/lumenbackpacks-${property("deps.lumenbackpacks")}+${property("deps.minecraft")}.jar"))
    localRuntime(files("libs/lumenbackpacks-${property("deps.lumenbackpacks")}+${property("deps.minecraft")}.jar"))
    testRuntimeOnly(files("libs/lumenui-${property("deps.lumenui")}+${property("deps.minecraft")}.jar")) // reflection on FilterScreen
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    forkEvery = 1 // FilterScreenNoWorldTest needs a JVM where no other test bound the item components
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") { expand("version" to project.version) }
}

fabricApi {
    configureTests {
        createSourceSet = true
        modId = "lumenautoshulker-gametest"
        enableGameTests = false
        enableClientGameTests = false
        eula = true
        clearRunDirectory = true
    }
}

loom {
    runs {
        create("serverTest") {
            server()
            name = "Server stress test"
            runDir = "build/servertest-run"
            source(sourceSets["gametest"])
            property("lumenautoshulker.servertest", "true")
            ideConfigGenerated(false)
        }
    }
}

// Headless dedicated-server test: real tick loop, exits non-zero on failure.
tasks.register("prepareServerTest") {
    val dir = layout.buildDirectory.dir("servertest-run")
    doFirst {
        val d = dir.get().asFile
        d.mkdirs()
        File(d, "eula.txt").writeText("eula=true\n")
        File(d, "server.properties").writeText(
            "online-mode=false\nlevel-type=minecraft\\:flat\nspawn-protection=0\nview-distance=4\n" +
            "simulation-distance=4\nspawn-monsters=false\nspawn-animals=false\ngenerate-structures=false\n" +
            "level-name=world\nmax-tick-time=-1\nserver-port=25817\n")
        File(d, "world").deleteRecursively()
    }
}
tasks.matching { it.name == "runServerTest" }.configureEach { dependsOn("prepareServerTest") }

// The server test sets up a worn backpack, so it compiles against the (optional) LumenBackpacks jar too.
afterEvaluate {
    dependencies { add("gametestCompileOnly", files("libs/lumenbackpacks-${property("deps.lumenbackpacks")}+${property("deps.minecraft")}.jar")) }
}
