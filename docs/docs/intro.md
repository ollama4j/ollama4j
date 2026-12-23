---
sidebar_position: 1

title: Introduction
---

import LatestRelease from '@site/src/components/LatestRelease';
import AddToYourProject from '@site/src/components/AddToYourProject';

# Introduction

### 🦙 What is Ollama?

[Ollama](https://ollama.ai/) is an advanced AI tool that allows users to easily set up and run large language models
locally (in CPU and GPU
modes). With Ollama, users can leverage powerful language models such as Llama 2 and even customize and create their own
models.

### 👨‍💻 Why Ollama4j?

Ollama4j was built for the simple purpose of integrating Ollama with Java applications.

```mermaid
  flowchart LR
    o4j[Ollama4j]
    o[Ollama Server]
    o4j -->|Communicates with| o;
    m[Models]
    p[Your Java Project]
    subgraph Your Java Environment
        direction TB
        p -->|Uses| o4j
    end
    subgraph Ollama Setup
        direction TB
        o -->|Manages| m
    end
```

### Getting Started

#### What you'll need

- **[Ollama](https://ollama.ai/download)**
- **[Oracle JDK](https://www.oracle.com/java/technologies/javase/jdk11-archive-downloads.html)** or
  **[Open JDK](https://jdk.java.net/archive/)** 11.0 or above.
- **[Maven](https://maven.apache.org/download.cgi)**

#### Start Ollama server

The easiest way of getting started with Ollama server is with [Docker](https://docs.docker.com/get-started/overview/).
But if you choose to run the
Ollama server directly, **[download](https://ollama.ai/download)** the distribution of your choice
and follow the installation process.

#### With Docker

##### Run in CPU mode:

```bash
docker run -it -v ~/ollama:/root/.ollama -p 11434:11434 ollama/ollama
```

##### Run in GPU mode:

```bash
docker run -it --gpus=all -v ~/ollama:/root/.ollama -p 11434:11434 ollama/ollama
```

You can type this command into Command Prompt, Powershell, Terminal, or any other integrated
terminal of your code editor.

The command runs the Ollama server locally at **http://localhost:11434/**.

#### Setup your project

Add the dependency to your project's `pom.xml`.

<AddToYourProject/>

<div style={{ marginTop: '2rem', marginBottom: '2rem', fontSize: '1em', textAlign: 'left', display: 'flex', justifyContent: 'left'}}>
    <LatestRelease showReleaseDate={true} style={{textAlign: 'left', fontWeight: 'normal'}}/>
</div>

Find the latest version of the library from [Maven Central Repository](https://central.sonatype.com/artifact/io.github.ollama4j/ollama4j).

You might want to include an implementation of [SL4J](https://www.slf4j.org/) logger in your `pom.xml` file. For
example,

Use `slf4j-jdk14` implementation:

```xml
<dependency>
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-jdk14</artifactId>
    <version>2.0.9</version> <!--Replace with appropriate version-->
</dependency>
```

or use `logback-classic` implementation:

```xml
<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-classic</artifactId>
    <version>1.3.11</version> <!--Replace with appropriate version-->
</dependency>
```

or use other suitable implementations.

Create a new Java class in your project and add this code.

```java
import io.github.ollama4j.Ollama;

public class OllamaTest {

    public static void main(String[] args) {
        Ollama ollama = new Ollama();

        boolean isOllamaServerReachable = ollama.ping();

        System.out.println("Is Ollama server running: " + isOllamaServerReachable);
    }
}
```
This uses the default Ollama host as `http://localhost:11434`.

Specify a different Ollama host that you want to connect to.

```java
import io.github.ollama4j.Ollama;

public class OllamaTest {

    public static void main(String[] args) {
        String host = "http://localhost:11434/";

        Ollama ollama = new Ollama(host);

        boolean isOllamaServerReachable = ollama.ping();

        System.out.println("Is Ollama server running: " + isOllamaServerReachable);
    }
}
```

---

## Who's using Ollama4j?

Ollama4j is used across open-source projects, tools, and academic research.

| # | Project / Work | Description | Link |
|---|----------------|-------------|------|
| 1 | Datafaker | A library to generate fake data | [GitHub](https://github.com/datafaker-net/datafaker-experimental/tree/main/ollama-api) |
| 2 | Vaadin Web UI | UI-Tester for interactions with Ollama via ollama4j | [GitHub](https://github.com/TEAMPB/ollama4j-vaadin-ui) |
| 3 | ollama-translator | A Minecraft 1.20.6 Spigot plugin that translates all messages into a specific target language via Ollama | [GitHub](https://github.com/liebki/ollama-translator) |
| 4 | AI Player | A Minecraft mod that adds an intelligent "second player" to the game | [GitHub](https://github.com/shasankp000/AI-Player) |
| 5 | Ollama4j Web UI | A web UI for Ollama written in Java using Spring Boot, Vaadin, and Ollama4j | [GitHub](https://github.com/ollama4j/ollama4j-web-ui) |
| 6 | JnsCLI | A command-line tool for Jenkins with AI-powered error analysis | [GitHub](https://github.com/mirum8/jnscli) |
| 7 | Katie Backend | An open-source AI-based question-answering platform for private domain knowledge | [GitHub](https://github.com/wyona/katie-backend) |
| 8 | Research Article | *Large language model based mutations in genetic improvement* — published on NIH / NCBI | [Website](https://pmc.ncbi.nlm.nih.gov/articles/PMC11750896/) |
| 9 | M.Sc. Thesis — Aalto University | *Large language models in reverse engineering for annotating decompiled code* — a Ghidra extension that uses LLMs via ollama4j to annotate decompiled code for malware analysis and vulnerability research. By Olli Pasanen, February 2025. | [PDF](https://aaltodoc.aalto.fi/bitstreams/d51d1096-89d2-4086-8b46-d7e75ef963f6/download) |
| 10 | Research Article — Springer | *Enhancing search-based testing with LLMs for finding bugs in system simulators* — introduces SearchSYS, a tool that uses LLMs via ollama4j to generate C programs as fuzzing seeds for testing the gem5 CPU simulator, discovering 21 new bugs. Published in *Automated Software Engineering*, Vol. 32 No. 2, July 2025. By Dakhama, Even-Mendoza, Langdon, Menéndez, Petke. | [Springer](https://link.springer.com/article/10.1007/s10515-025-00531-7) |
| 11 | Future AGI — TraceAI | An LLM observability platform that provides `TracedOllamaAPI`, a tracing wrapper around ollama4j for capturing chat and embedding spans in Java applications, with token usage, model metadata, and request/response content exported to the Future AGI platform. | [Docs](https://docs.futureagi.com/docs/integrations/traceai/java/llm-providers/) |
| 12 | Conference Talk — Community Over Code Glasgow 2026 | *Groovy and AI* — a conference talk that covers using ollama4j within Apache Groovy for local LLM integration. Ollama4j is demonstrated from [33:45 to 36:50](https://www.youtube.com/watch?v=E-zUXtKaZLs&t=2025s). | [YouTube](https://www.youtube.com/watch?v=E-zUXtKaZLs&t=2025s) |
| 13 | Conference Talk — JavaOne 2026 | *Caching for Agentic Java Systems: Internal, Distributed, and Semantic* — a talk by Dmitry Polyakovsky covering in-process (Caffeine), distributed (Redisson/Valkey), and semantic (vector similarity) caching layers for Java LLM applications, with ollama4j featured from [44:55 to 47:54](https://www.youtube.com/watch?v=YPxMiaXToWs&t=2695s). | [YouTube](https://www.youtube.com/watch?v=YPxMiaXToWs&t=2695s) |
| 14 | 🏆 Apache Flink Agents | **Apache Flink Agents** is an official Apache Software Foundation project — an Agentic AI framework built on Apache Flink. Ollama4j is a first-class integration, powering the Ollama chat-model provider alongside OpenAI, Anthropic, Google Gemini, AWS Bedrock, and WatsonX. | [GitHub](https://github.com/apache/flink-agents) |
