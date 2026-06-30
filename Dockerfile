# Modern-Java dev box for vibe coding: JDK 25 (LTS) + Maven + JBang
FROM eclipse-temurin:25-jdk

RUN apt-get update && apt-get install -y --no-install-recommends \
        curl unzip zip ca-certificates bash \
    && rm -rf /var/lib/apt/lists/*

# Maven from the binary tarball (apt's maven would drag in a second JDK)
ARG MAVEN_VERSION=3.9.9
RUN curl -fsSL "https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz" \
      -o /tmp/maven.tar.gz \
    && tar -xzf /tmp/maven.tar.gz -C /opt \
    && ln -s "/opt/apache-maven-${MAVEN_VERSION}/bin/mvn" /usr/local/bin/mvn \
    && rm /tmp/maven.tar.gz

# JBang: single-file Java with inline dependencies — the fast vibe-coding loop
RUN curl -Ls https://sh.jbang.dev | bash -s - version
ENV PATH="/root/.jbang/bin:${PATH}"
# Let JBang use the container's JDK 25 instead of downloading its own
ENV JAVA_HOME=/opt/java/openjdk

WORKDIR /work
