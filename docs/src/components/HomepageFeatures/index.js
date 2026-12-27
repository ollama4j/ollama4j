import clsx from 'clsx';
import Heading from '@theme/Heading';
import styles from './styles.module.css';
import Ollama4jUIImageCarousel from '@site/src/components/Ollama4jUIImageCarousel';

const FeatureList = [
  {
    title: 'Developer-Friendly',
    Svg: require('@site/static/img/dev-friendly.png').default,
    description: (
      <>
        Provides clean and simple <code>APIs</code> for interacting with Ollama, including model management, chat functionalities, and authentication capability when Ollama is deployed behind proxy server.
      </>
    ),
  },
  {
    title: 'Chat with Images',
    Svg: require('@site/static/img/chat-with-images.png').default,
    description: (
      <>
        Supports interactions with vision/image models, allowing you to build applications that can understand and respond to visual content.  Upload images directly into your chat sessions and receive intelligent, context-aware replies.
      </>
    ),
  },
  {
    title: 'Tools Support',
    Svg: require('@site/static/img/chat-with-tools.png').default,
    description: (
      <>
        Supports tool/function calling (including MCP tools 🤩) with tool calling models such as mistral, llama3.x, qwen, etc. Empower your models to interact with external services and data sources, enabling more complex and dynamic AI workflows.
      </>
    ),
  },
];
const UsageList = [
  {
    title: 'Datafaker',
    Svg: require('@site/static/img/datafaker.svg').default,
    link: 'https://github.com/datafaker-net/datafaker-experimental/tree/main/ollama-api',
    description: (
      <>
        A powerful fake data generation library designed for JVM programs, offering over 200 data providers to easily create realistic and diverse datasets within minutes.
      </>
    ),
    imageSize: '20%',
  },
  {
    title: 'Vaadin Web UI',
    icon: '🖥️',
    link: 'https://github.com/TEAMPB/ollama4j-vaadin-ui',
    description: (
      <>
        UI-Tester for interactions with Ollama via ollama4j.
      </>
    ),
  },
  {
    title: 'Ollama Translator Plugin',
    Svg: require('@site/static/img/minecraft-spigot.svg').default,
    link: 'https://github.com/liebki/ollama-translator',
    description: (
      <>
        A Minecraft 1.20.6 Spigot plugin that translates all messages into a specific target language via Ollama.
      </>
    ),
    imageSize: '20%',
  },
  {
    title: 'AI Player',
    Svg: require('@site/static/img/ai-player.svg').default,
    link: 'https://modrinth.com/mod/ai-player',
    description: (
      <>
        A Minecraft mod that adds an intelligent &ldquo;second player&rdquo; to the game.
      </>
    ),
    imageSize: '15%',
  },
  {
    title: 'Ollama4j Web UI',
    icon: '🌐',
    link: 'https://github.com/ollama4j/ollama4j-web-ui',
    description: (
      <>
        A web UI for Ollama written in Java using Spring Boot, Vaadin, and Ollama4j.
      </>
    ),
  },
  {
    title: 'JnsCLI',
    Svg: require('@site/static/img/jnscli.svg').default,
    link: 'https://github.com/mirum8/jnscli',
    description: (
      <>
        A command-line tool for Jenkins that manages jobs, builds, and configurations directly from the terminal, with AI-powered error analysis.
      </>
    ),
    imageSize: '20%',
  },
  {
    title: 'Katie Backend',
    Svg: require('@site/static/img/katie_logo_v3.svg').default,
    link: 'https://github.com/wyona/katie-backend',
    description: (
      <>
        An open-source AI-based question-answering platform for accessing private domain knowledge.
      </>
    ),
    imageSize: '30%',
  },
  {
    title: 'TeleLlama3 Bot',
    icon: '🤖',
    link: 'https://git.hiast.edu.sy/mohamadbashar.disoki/telellama3-bot',
    description: (
      <>
        A question-answering Telegram bot powered by Ollama4j.
      </>
    ),
  },
  {
    title: 'moqui-wechat',
    icon: '💬',
    link: 'https://github.com/heguangyong/moqui-wechat',
    description: (
      <>
        A moqui-wechat component integrating Ollama4j.
      </>
    ),
  },
  {
    title: 'B4X',
    icon: '🛠️',
    link: 'https://www.b4x.com/android/forum/threads/ollama4j-library-pnd_ollama4j-your-local-offline-llm-like-chatgpt.165003/',
    description: (
      <>
        A set of simple and powerful RAD tools for Desktop and Server development with an Ollama4j wrapper library.
      </>
    ),
  },
  {
    title: 'Research Article — NIH / NCBI',
    Svg: require('@site/static/img/pmc-logo.svg').default,
    link: 'https://pmc.ncbi.nlm.nih.gov/articles/PMC11750896/',
    description: (
      <>
        <em>Large language model based mutations in genetic improvement</em> — published on the National Library of Medicine (PubMed Central).
      </>
    ),
    imageSize: '50%',
  },
  {
    title: 'renaime',
    icon: '🖼️',
    link: 'https://devpost.com/software/renaime',
    description: (
      <>
        A LLaVa-powered tool that automatically renames image files having messy file names.
      </>
    ),
  },
  {
    title: 'M.Sc. Thesis — Aalto University',
    icon: '🎓',
    link: 'https://aaltodoc.aalto.fi/bitstreams/d51d1096-89d2-4086-8b46-d7e75ef963f6/download',
    description: (
      <>
        <em>Large language models in reverse engineering for annotating decompiled code</em> — implements a Ghidra extension using LLMs via ollama4j for malware analysis and vulnerability research. By Olli Pasanen, Feb 2025.
      </>
    ),
  },
  {
    title: 'Research Article — Springer',
    icon: '📄',
    link: 'https://link.springer.com/article/10.1007/s10515-025-00531-7',
    description: (
      <>
        <em>Enhancing search-based testing with LLMs for finding bugs in system simulators</em> — introduces SearchSYS, using LLMs via ollama4j to fuzz-test the gem5 CPU simulator, discovering 21 new bugs (<em>Automated Software Engineering</em>, July 2025).
      </>
    ),
  },
  {
    title: 'Future AGI — TraceAI',
    icon: '📊',
    link: 'https://docs.futureagi.com/docs/integrations/traceai/java/llm-providers/',
    description: (
      <>
        An LLM observability platform providing <code>TracedOllamaAPI</code>, a tracing wrapper around ollama4j for capturing chat and embedding spans in Java applications.
      </>
    ),
  },
  {
    title: '🏆 Apache Flink Agents',
    icon: '🏆',
    link: 'https://github.com/apache/flink-agents',
    description: (
      <>
        <strong>Apache Flink Agents</strong> is an official Apache Software Foundation Agentic AI framework built on Apache Flink, where Ollama4j powers the Ollama chat-model provider.
      </>
    ),
  },
];

const FeaturedTalks = [
  {
    title: 'Tame Your Llama: Run AI in Java — JNation (Lutske de Leeuw)',
    embedUrl: 'https://www.youtube.com/embed/XvmGqpzepDM?start=966',
  },
  {
    title: 'Groovy and AI — Community Over Code Glasgow 2026',
    embedUrl: 'https://www.youtube.com/embed/E-zUXtKaZLs?start=2025',
  },
  {
    title: 'Caching for Agentic Java Systems — JavaOne 2026 (Dmitry Polyakovsky)',
    embedUrl: 'https://www.youtube.com/embed/YPxMiaXToWs?start=2695',
  },
];

const ArticlesAndMentions = [
  {
    title: 'Running LLM locally using Java',
    label: 'Article by Stephan Janssen (LinkedIn)',
    url: 'https://www.linkedin.com/pulse/running-llm-locally-using-java-stephan-janssen-g4mue',
  },
  {
    title: 'Java library announcement',
    label: 'Post by Markus Klenke (LinkedIn)',
    url: 'https://www.linkedin.com/posts/markus-klenke-61041086_github-amithkoujalgiollama4j-java-library-activity-7166431630939639808-JyEH',
  },
  {
    title: 'Tame Your Llama: Run AI in Java',
    links: [
      { label: '🎤 JNation Talk: Presented by Lutske de Leeuw', url: 'https://youtu.be/XvmGqpzepDM?t=966' },
      { label: '📝 In-depth Forum Article', url: 'https://javapro.io/2025/10/15/tame-your-llama-run-ai-in-java/' },
      { label: '🐦 Announcement on X (Twitter)', url: 'https://x.com/JAVAPROmagazin/status/1978347624265646211' },
    ],
  },
  {
    title: 'First Conversation with Deepseek Model',
    label: 'Post by Ghaffar Mallah (LinkedIn)',
    url: 'https://www.linkedin.com/posts/ghaffarmallah_ok-ai-i-finally-see-you-with-deepseek-hype-activity-7290019964533526529-G5cq',
  },
  {
    title: 'From Llamas to Lightsabers: AI in Java',
    label: 'Post by Lutske (LinkedIn)',
    url: 'https://www.linkedin.com/posts/lutske_utrechtjug-tameyourllama-java-activity-7386315122748706816-6A_j',
  },
  {
    title: 'LlamaFX Project',
    label: 'LinkedIn post by William Antônio Siqueira',
    url: 'https://www.linkedin.com/posts/william-ant%C3%B4nio-siqueira-968bba14_yesterday-i-started-a-pet-project-to-test-activity-7311293892551712768-hWcD',
  },
  {
    title: 'Exploring AI with Groovy™',
    links: [
      { label: 'LinkedIn post by Paul William King', url: 'https://www.linkedin.com/posts/paulwilliamking_embabel-groovylang-ollama4j-activity-7383995871564226561-ZHzt' },
      { label: 'Groovy blog', url: 'https://groovy.apache.org/blog/groovy-ai' },
    ],
  },
  {
    title: 'Groovy and AI',
    label: '🎤 Community Over Code Glasgow 2026 (from 33:45)',
    url: 'https://www.youtube.com/watch?v=E-zUXtKaZLs&t=2025s',
  },
  {
    title: 'Caching for Agentic Java Systems: Internal, Distributed, and Semantic',
    label: '🎤 JavaOne 2026, by Dmitry Polyakovsky (from 44:55)',
    url: 'https://www.youtube.com/watch?v=YPxMiaXToWs&t=2695s',
  },
];

function Feature({ Svg, title, description }) {
  // Accept either a PNG path or the old Svg; here, Svg is actually a PNG path string if set as such.
  const isPng = typeof Svg === "string" && Svg.endsWith(".png");
  return (
    <div className={clsx('col col--4')}>
      <div className="text--center">
        {isPng ? (
          <img src={Svg} className={`${styles.featureSvg} feature-image`} alt={title} />
        ) : (
          <Svg className={styles.featureSvg} role="img" />
        )}
      </div>
      <div className="text--center padding-horiz--md">
        <Heading as="h3">{title}</Heading>
        <p>{description}</p>
      </div>
    </div>
  );
}

function Usage({ Svg, icon, title, description, link, imageSize }) {
  return (
    <div className={clsx('col col--4')} style={{ marginBottom: '2rem' }}>
      <div className="text--center">
        {Svg ? (
          <Svg className={styles.featureSvg} role="img" style={{ width: imageSize }} />
        ) : (
          <div
            style={{
              height: '200px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              fontSize: '4rem',
            }}
            aria-hidden="true"
          >
            {icon || '🚀'}
          </div>
        )}
      </div>
      <div className="text--center padding-horiz--md">
        <Heading as="h3" style={{ color: 'red' }}>
          {link ? (
            <a href={link} target="_blank" rel="noopener noreferrer" style={{ color: '#11bc11' }}>
              {title}
            </a>
          ) : (
            <span style={{ color: 'red' }}>{title}</span>
          )}
        </Heading>
        <p>{description}</p>
      </div>
    </div>
  );
}

export default function HomepageFeatures() {
  return (
    <>
      <section className={styles.features}>
        <div className="container">
          <div className="row">
            {FeatureList.map((props, idx) => (
              <Feature key={idx} {...props} />
            ))}
          </div>
        </div>
      </section>
      <section className={styles.features} style={{ paddingTop: '2rem', paddingBottom: '2rem' }}>
        <div className="container">
          <div style={{ fontSize: '20px', fontWeight: 'bold', display: 'flex', flexDirection: 'column', alignItems: 'center', marginBottom: '1.5rem' }}>
            Featured Talks
          </div>
          <div className="row">
            {FeaturedTalks.map((talk, idx) => (
              <div key={idx} className={clsx('col col--4')} style={{ marginBottom: '1.5rem' }}>
                <div style={{ position: 'relative', paddingBottom: '56.25%', height: 0, overflow: 'hidden', borderRadius: '12px' }}>
                  <iframe
                    src={talk.embedUrl}
                    title={talk.title}
                    frameBorder="0"
                    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                    allowFullScreen
                    style={{ position: 'absolute', top: 0, left: 0, width: '100%', height: '100%', borderRadius: '12px' }}
                  ></iframe>
                </div>
                <p className="text--center" style={{ marginTop: '0.75rem', fontWeight: 500 }}>
                  {talk.title}
                </p>
              </div>
            ))}
          </div>
        </div>
      </section>
      <section className={styles.features} style={{ paddingTop: '1rem', paddingBottom: '2rem' }}>
        <div className="container">
          <div style={{ fontSize: '20px', fontWeight: 'bold', display: 'flex', flexDirection: 'column', alignItems: 'center', marginBottom: '1rem' }}>
            Articles &amp; Community Mentions
          </div>
          <div style={{ maxWidth: '800px', margin: '0 auto' }}>
            <ul>
              {ArticlesAndMentions.map((item, idx) => (
                <li key={idx} style={{ marginBottom: '0.5rem' }}>
                  <strong>{item.title}</strong>
                  {item.url && (
                    <>
                      {' '}—{' '}
                      <a href={item.url} target="_blank" rel="noopener noreferrer">
                        {item.label}
                      </a>
                    </>
                  )}
                  {item.links && (
                    <ul style={{ marginTop: '0.25rem' }}>
                      {item.links.map((subLink, subIdx) => (
                        <li key={subIdx}>
                          <a href={subLink.url} target="_blank" rel="noopener noreferrer">
                            {subLink.label}
                          </a>
                        </li>
                      ))}
                    </ul>
                  )}
                </li>
              ))}
            </ul>
          </div>
        </div>
      </section>
      <section className={styles.features}>
        <div className="container">
          <div style={{ fontSize: '20px', fontWeight: 'bold', display: 'flex', flexDirection: 'column', alignItems: 'center', marginBottom: '1.5rem' }}>
            Check out who's using Ollama4j
          </div>
          <div className="row">
            {UsageList.map((props, idx) => (
              <Usage key={idx} {...props} />
            ))}
          </div>
        </div>
      </section>

      <section className={styles.features}>
        <div className="container">
          <Ollama4jUIImageCarousel></Ollama4jUIImageCarousel>
        </div>
      </section>
    </>
  );
}
