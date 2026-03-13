# Enterprise Architect Sentinel - Project Roadmap

## Vision

Build an Enterprise Architect Sentinel for the Spring PetClinic ecosystem.

## Project Description

The Enterprise Architect Sentinel is an Agentic AI System that serves as an intelligent **"Co-Pilot"** and **"Gatekeeper"** for large-scale Java/Spring and Angular architectures. It aims to reduce the cognitive load on Senior Architects by automating codebase analysis, enforcing governance, and providing a safe, **"Human-in-the-Loop" (HITL)** mechanism for architectural changes.

---

## Technology Stack

### Backend
- **Framework**: Spring Boot 4.0.3
- **Java**: Java 21 with Virtual Threads
- **AI Orchestration**: LangChain4j 1.0.0
- **Vector Store**: PGVector (PostgreSQL 17 with pgvector extension)
- **Embeddings**: OpenAI text-embedding-3-large (3072 dimensions)
- **Chat Model**: OpenAI GPT-4o

### Frontend
- **Framework**: Angular 21
- **Protocol**: Model Context Protocol (MCP)

### Target Codebase
- **Spring PetClinic** microservices ecosystem

---

## Architectural Constraints

1. **No direct cross-service database access** - All inter-service communication must go through APIs
2. **Use Jakarta EE 11 / Spring Boot 4.0.3 standards** - Maintain compliance with latest enterprise standards

---

## Development Stages

### Stage 1: Semantic Indexing

**Goal**: Build a high-performance RAG (Retrieval-Augmented Generation) pipeline to "read" and "understand" the target codebase.

**Technology**:
- Spring Boot 4.0.3
- Java 21 Virtual Threads
- LangChain4j 1.0.0
- PGVector with HNSW indexing

**AI Requirements**:
- Use LangChain4j splitters to handle Java/TypeScript syntax-aware chunking
- Leverage OpenAI text-embedding-3-large for high-quality embeddings

**Key Inputs**:
- Spring PetClinic Source Code
- PGVector Docker instance

**Key Outputs**:
- A searchable vector index of the entire microservice ecosystem
- Fast similarity search using HNSW (Hierarchical Navigable Small World) algorithm

**Configuration**:
```yaml
Chunk Size: 1000 tokens
Chunk Overlap: 200 tokens
Vector Dimensions: 3072
Index Type: HNSW with cosine distance
```

---

### Stage 2: Governance and Onboarding

**Goal**: Implement "Architectural Guardrails" and automated developer onboarding.

**AI Requirements**:
- Multimodal RAG (PDF + Code)
- Structured output generation
- Policy enforcement rules

**Key Inputs**:
- Corporate Architecture PDF/Markdown documents
- Existing vector index from Stage 1
- Governance policies and architectural standards

**Key Outputs**:
- Automated audit reports flagging violations (e.g., direct database access across services)
- Live Mermaid.js diagrams for newcomers
- Interactive onboarding documentation
- Real-time architecture compliance checks

**Use Cases**:
- Detect violations of "no direct cross-service database access" constraint
- Generate architecture decision records (ADRs)
- Create visual system diagrams from codebase analysis
- Provide context-aware onboarding materials

---

### Stage 3: Autonomous Investigation (Tool-Use)

**Goal**: Transform the Sentinel from a "searcher" into an "agent" that can investigate the system.

**AI Requirements**:
- Agentic ReAct (Reasoning + Acting) loops
- Advanced function calling
- Multi-step planning and execution

**Key Inputs**:
- Custom Java `@Tools`:
  - File I/O operations
  - Maven dependency tree analyzer
  - Git history and blame analysis
  - Code structure navigation

**Key Outputs**:
- **"Blast Radius" reports** - Predicting exactly which Angular components or Java services will break if a specific change is made
- Impact analysis across microservices
- Dependency chain visualization
- Risk assessment scores

**Agent Capabilities**:
1. **Code Navigation**: Traverse project structure, read files, analyze dependencies
2. **Git Analysis**: Examine commit history, identify contributors, track changes
3. **Maven Analysis**: Understand dependency trees, detect version conflicts
4. **Impact Assessment**: Multi-hop reasoning to predict cascading effects of changes

**Example Flow**:
```
User: "What happens if I change the User entity in the customers-service?"

Agent Process:
1. Read User entity definition
2. Find all references in customers-service
3. Check for REST API contracts exposing User
4. Search for clients consuming those APIs
5. Analyze downstream Angular components
6. Generate blast radius report with affected files
```

---

### Stage 4: The Sentinel Dashboard (HITL and MCP)

**Goal**: A professional interface for Human-in-the-Loop (HITL) governance.

**AI Requirements**:
- Streaming state management
- Standardized tool exposure via MCP (Model Context Protocol)
- Real-time updates and notifications

**Key Inputs**:
- Angular 21 Frontend application
- MCP (Model Context Protocol) SDK
- WebSocket/SSE for real-time streaming

**Key Outputs**:
- Real-time dashboard showing the "Agent's Thoughts" (Chain-of-Thought reasoning)
- Approval queue for high-risk architectural changes
- Interactive code review interface
- Live collaboration workspace

**Dashboard Features**:

#### 1. Agent Monitoring
- Live stream of agent reasoning process
- Tool invocation history
- Token usage and cost tracking
- Performance metrics

#### 2. HITL Approval Queue
- Pending architectural change requests
- Risk assessment for each change
- One-click approve/reject workflow
- Comment and feedback system

#### 3. Codebase Insights
- Architecture visualization (Mermaid.js diagrams)
- Dependency graphs
- Hotspot analysis (frequently changed files)
- Technical debt metrics

#### 4. Governance Dashboard
- Compliance status per service
- Violation alerts and trends
- Policy enforcement statistics
- Audit trail

#### 5. Developer Portal
- Interactive Q&A with the codebase
- Onboarding wizard
- Best practices documentation
- Code examples and patterns

---

## Implementation Roadmap

### Phase 1: Foundation (Current)
- [x] Project structure setup
- [x] Spring Boot 4.0.3 configuration
- [x] LangChain4j 1.0.0 integration
- [x] PGVector Docker setup with PostgreSQL 17
- [x] HNSW index configuration (3072 dimensions)
- [ ] Application configuration and environment setup
- [ ] Basic health checks and actuator endpoints

### Phase 2: Stage 1 Implementation
- [ ] File ingestion pipeline (Java/TypeScript parsers)
- [ ] Syntax-aware chunking strategy
- [ ] Embedding generation and storage
- [ ] Vector similarity search API
- [ ] Batch processing for large codebases
- [ ] Integration tests with sample Spring PetClinic code

### Phase 3: Stage 2 Implementation
- [ ] Policy rule engine
- [ ] PDF document ingestion
- [ ] Multimodal RAG pipeline
- [ ] Violation detection algorithms
- [ ] Mermaid.js diagram generation
- [ ] Onboarding content generation

### Phase 4: Stage 3 Implementation
- [ ] ReAct agent loop implementation
- [ ] Custom tool development:
  - File I/O tool
  - Maven analyzer tool
  - Git history tool
- [ ] Multi-step planning engine
- [ ] Blast radius calculation algorithm
- [ ] Impact analysis reports

### Phase 5: Stage 4 Implementation
- [ ] Angular 21 dashboard setup
- [ ] MCP protocol integration
- [ ] WebSocket/SSE streaming
- [ ] Real-time UI components
- [ ] HITL approval workflow
- [ ] Authentication and authorization

### Phase 6: Integration & Testing
- [ ] End-to-end testing with Spring PetClinic
- [ ] Performance optimization
- [ ] Security hardening
- [ ] Documentation and deployment guides

---

## Success Metrics

### Stage 1
- Time to index entire Spring PetClinic codebase < 5 minutes
- Query response time < 500ms
- Retrieval precision > 90%

### Stage 2
- Policy violation detection accuracy > 95%
- False positive rate < 5%
- Onboarding documentation completeness score > 90%

### Stage 3
- Blast radius prediction accuracy > 85%
- Agent success rate (completing tasks without errors) > 90%
- Average investigation depth: 3-5 tool invocations

### Stage 4
- Dashboard load time < 2 seconds
- Real-time update latency < 100ms
- User approval workflow completion time < 2 minutes
- System uptime > 99.9%

---

## Risk Mitigation

### Technical Risks
1. **Vector search performance degradation with scale**
   - Mitigation: HNSW indexing, query optimization, caching layer

2. **LLM hallucination in code analysis**
   - Mitigation: RAG grounding, confidence scores, human verification

3. **Agent infinite loops or excessive API calls**
   - Mitigation: Max iteration limits, cost budgets, circuit breakers

### Business Risks
1. **Resistance to AI-driven governance**
   - Mitigation: HITL workflow, transparent reasoning, gradual rollout

2. **Privacy concerns with code indexing**
   - Mitigation: On-premise deployment, encryption, access controls

---

## Future Enhancements

- **Multi-LLM support**: Add Anthropic Claude, Azure OpenAI providers
- **Code generation**: Safe, policy-compliant code generation with approval
- **Continuous monitoring**: Real-time codebase drift detection
- **Integration with CI/CD**: Pre-commit hooks for governance checks
- **Multi-codebase support**: Analyze multiple projects simultaneously
- **Natural language queries**: ChatGPT-style interface for architecture questions

---

## References

- [Spring Boot 4.0.3 Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [LangChain4j Documentation](https://docs.langchain4j.dev/)
- [PGVector GitHub](https://github.com/pgvector/pgvector)
- [Model Context Protocol (MCP)](https://modelcontextprotocol.io/)
- [Spring PetClinic Microservices](https://github.com/spring-petclinic/spring-petclinic-microservices)

---

**Last Updated**: 2026-03-09
**Version**: 1.0.0-SNAPSHOT
**Status**: Phase 1 (Foundation) - In Progress
