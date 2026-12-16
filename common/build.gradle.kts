dependencies {
    compileOnly("com.zaxxer:HikariCP:4.0.3")
    compileOnly("com.mysql:mysql-connector-j:9.2.0")
    compileOnly("org.yaml:snakeyaml:2.0")
    compileOnly("net.luckperms:api:5.4")
    testImplementation(kotlin("test"))
    testImplementation("org.slf4j:slf4j-api:2.0.16")
    testImplementation("net.kyori:adventure-api:4.17.0")
    testImplementation("net.kyori:adventure-text-serializer-legacy:4.17.0")
    testImplementation("net.luckperms:api:5.4")
}

val templateSource = file("src/main/templates")
val templateDest = layout.buildDirectory.dir("generated/sources/templates")
val generateTemplates = tasks.register<Copy>("generateTemplates") {
    val props = mapOf("version" to project.parent?.version)
    inputs.properties(props)

    from(templateSource)
    into(templateDest)
    expand(props)
}

sourceSets.main.configure {
    java.srcDir(generateTemplates.map { it.outputs })
}
