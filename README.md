# Resume Tailor (Java, Spring Boot)

Production-ready, lightweight backend that tailors a resume to a job description and generates downloadable PDF/LaTeX outputs.

## Highlights

- End-to-end pipeline: Resume input -> job analysis -> tailoring -> LaTeX -> PDF
- Multiple inputs: resume JSON or text, job text or URL
- Downloadable outputs: tokenized PDF/LaTeX routes
- Fast and modular architecture with clean service boundaries
- Resume-safe tailoring: no fabricated experience

## Demo API Flow

1. `POST /generate-resume`
2. Receive `pdfUrl` like `/files/{token}/resume.pdf`
3. Download generated files directly

## Why this design

- **Fast path first**: rule-based parsing and keyword matching keeps latency low.
- **Modular core**: parser, analyzer, tailoring, LaTeX, and PDF compiler are separate services.
- **Truthful tailoring**: rewrites only existing bullets; no fake experience insertion.
- **No database**: writes temporary artifacts to local output folder.

## Architecture

1. **Input Layer**
   - Accepts `resume` JSON or `resumeText`
   - Accepts `job_description` or `job_url`
   - URL content scraped with `Jsoup`

2. **Processing Layer**
   - `ResumeParserService` (+ `RuleBasedResumeTextParser`)
   - `JobAnalyzerService` (required skills, keywords, responsibilities)
   - `TailoringEngineService` (keyword alignment, relevance ranking, bullet rewriting)

3. **LaTeX Generator**
   - `LatexGeneratorService` builds ATS-friendly single-column template

4. **PDF Builder**
   - `PdfBuilderService` runs `pdflatex` and returns path to generated PDF

5. **Output Layer**
   - Returns downloadable file URL + LaTeX source + matching diagnostics

## API

### POST `/generate-resume`

Example request:

```json
{
  "resume": {
    "name": "Nikita Yadav",
    "email": "nikita@example.com",
    "skills": ["Java", "Spring Boot", "MySQL"]
  },
  "job_description": "Looking for Java Spring Boot engineer with Docker and AWS"
}
```

### POST `/generate-resume-pdf`

Multipart form fields:

- `resume_pdf` (required, PDF file)
- `job_description` (optional)
- `job_url` (optional)

Response:

```json
{
  "pdfUrl": "/files/<token>/resume.pdf",
  "texUrl": "/files/<token>/resume.tex",
  "outputId": "<uuid>",
  "matchedKeywords": ["java"],
  "missingKeywords": ["docker"]
}
```

Example response:

```json
{
  "pdfUrl": "/files/<token>/resume.pdf",
  "outputId": "<uuid>",
  "latexSource": "\\documentclass...",
  "matchedKeywords": ["java", "spring boot"],
  "missingKeywords": ["docker", "aws"]
}
```

## Run

Requirements:
- Java 17+
- Maven 3.9+ (or use Maven Wrapper included in this repo)
- `pdflatex` available in PATH (TeX Live or MiKTeX)

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Server starts at `http://localhost:8080`.

Open the built-in basic UI at `http://localhost:8080/`.

Download endpoints:
- `GET /files/{token}/resume.pdf`
- `GET /files/{token}/resume.tex`

## CLI mode

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--cli --resume samples/resume.json --job samples/job.txt"
```

This prints generated PDF path and matched keywords.

## Sample files

- `samples/resume.json`
- `samples/job.txt`

## Local validation

```bash
./mvnw test
./mvnw package
```

## Suggested GitHub Repo Metadata

- Repo name: `resume-tailor-java`
- Topics: `java`, `spring-boot`, `nlp`, `latex`, `pdf-generation`, `resume`, `ats`
- Short description: `Tailor resumes to job descriptions and generate ATS-friendly PDF resumes via Spring Boot.`

## Deploy (Render)

This project is deployable as a web service on Render.

1. Push repo to GitHub.
2. In Render, create **Web Service** from this repo.
3. Use these settings:
   - Build Command: `./mvnw clean package -DskipTests`
   - Start Command: `java -jar target/resume-tailor-0.0.1-SNAPSHOT.jar`
4. Environment:
   - `PORT` is provided by Render automatically (already wired in app config).

Notes:
- PDF generation needs LaTeX available on host. If your platform image does not include LaTeX, use Docker deploy.

### Docker Deploy (recommended for hosted PDF support)

```bash
docker build -t resume-tailor-java .
docker run -p 8080:8080 resume-tailor-java
```

Then open `http://localhost:8080/`.

## Edge cases handled

- Missing `resume` and `resumeText` -> `400`
- Missing `job_description` and `job_url` -> `400`
- Invalid job URL scrape failure -> `400`
- LaTeX compiler failures -> `500` with error message

## Performance notes

- Current pipeline is CPU-light and IO-light, designed for low latency.
- Network scraping and `pdflatex` are dominant costs.
- To approach <5s consistently: keep template small, use local JD text when possible, and cache TeX installation startup overhead (or switch to `latexmk` persistent process later).

## Phase 2 hooks

- Replace rule-based rewriting with OpenAI/local LLM prompt chain
- ATS scoring module
- Multiple resume versions per job
- Skill-gap and cover letter generator
