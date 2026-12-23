/*
 * Copyright (c) 2016, marlonlom
 *
 * Licensed under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at:
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

plugins {
  id("java-library")
  alias(libs.plugins.kotlin.jvm)
  id("org.jetbrains.dokka")
  id("org.jetbrains.dokka-javadoc")
  id("maven-publish")
}

version = "4.3.1"

java {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17

  withSourcesJar()

  // archivesName = rootProject.name
}

tasks.withType<KotlinJvmCompile>().configureEach {
  compilerOptions {
    jvmTarget.set(
      org.jetbrains.kotlin.gradle.dsl.JvmTarget
        .fromTarget(JavaVersion.VERSION_17.majorVersion),
    )
  }
}

tasks.withType<Jar> {
  manifest {
    attributes["Main-Class"] = "com.github.marlonlom.utilities.timeago.TimeAgo"
    attributes["Package"] = "com.github.marlonlom.utilities.timeago"
    attributes["Created-By"] = "marlonlom"
  }
}

dependencies {
  testImplementation(libs.junit)
}

val dokkaJavadocJar by tasks.registering(Jar::class) {
  from(tasks.dokkaGeneratePublicationJavadoc.flatMap { it.outputDirectory })
  archiveClassifier.set("javadoc")
}

artifacts {
  add("archives", dokkaJavadocJar)
}

publishing {
  publications {
    create<MavenPublication>("maven") {
      groupId = "com.github.marlonlom"
      artifactId = "timeago"
      version = "$version"

      from(components["java"])

      pom {
        artifactId = "timeago"
        name = "Timeago"
        description = "Simple java library for displaying dates as relative time ago language."
        url = "https://github.com/marlonlom/timeago"
        packaging = "jar"

        licenses {
          license {
            name = "The Apache License, Version 2.0"
            url = "http://www.apache.org/licenses/LICENSE-2.0.txt"
            distribution = "repo"
            comments = "A business-friendly OSS license"
          }
        }

        scm {
          connection = "git@github.com:marlonlom/timeago.git"
          developerConnection = "git@github.com:marlonlom/timeago.git"
          url = "https://github.com/marlonlom/timeago"
        }
      }
    }
  }
}
