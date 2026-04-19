# Resume Tailor (Java, Spring Boot)

Production-ready, lightweight backend that tailors a resume to a job description and generates downloadable PDF/LaTeX outputs.

## Highlights

- End-to-end pipeline: Resume input -> job analysis -> tailoring -> LaTeX -> PDF
- Multiple inputs: resume JSON or text, job text or URL
- Downloadable outputs: tokenized PDF/LaTeX routes
- In-browser PDF preview before download
- Fast and modular architecture with clean service boundaries
- Resume-safe tailoring: no fabricated experience
- Professional tailoring policy enforced: targeted minimal edits only, no from-scratch resume generation

## Tailoring Policy (Enforced)

This project follows a strict policy:

"You are a professional resume tailoring agent. Your job is NOT to generate a resume from scratch.
Your job is to take an existing resume and make targeted, minimal edits to tailor it for a specific
job description. You must preserve all original data (name, education, projects, achievements,
certifications) exactly as provided — do not invent, rename, or replace any existing content."

Implemented behavior:
- Preserve identity, education, projects, achievements, and certifications from source inputs.
- Perform only minimal rewording and keyword alignment where there is honest basis.
- Mark JD keyword coverage as present/missing in the API output.

## ATS / LaTeX Standards Applied

Research-aligned defaults used by this project:
- Font size: `10.5pt` to `11pt` range (default: `11pt`)
- Margins: approximately `0.5in` each side for one-page fit
- Spacing: low `itemsep/topsep` with controlled `vspace` to avoid overflow
- ATS-safe structure: single-column, text-first, no images, no decorative layout columns
- Template base: Jake's Resume template structure and macros

Note: This backend currently accepts JSON/text/PDF extraction input. It does **not** accept source PDF as a semantic model input for exact layout recovery; use LaTeX source (`source_resume_latex`) for highest fidelity.

## Protocol-Driven Workflow

The backend now executes a protocol-aligned flow per request:

1. **Layout constants loaded** (`LayoutConstantsService`): font/margin/spacing defaults aligned to one-page ATS-safe output.
2. **Source extraction path** (`resume`, `resume_text`, or `source_resume_latex`): no synthetic sections created.
3. **JD keyword analysis** (`JobAnalyzerService` + `TailoringEngineService`): generates `[PRESENT]` and `[MISSING]` coverage report.
4. **Targeted edits only** (`TailoringEngineService`): minimal bullet-level wording alignment with honest-basis checks.
5. **One-page calibration** (`PageCalibrationService`): trims/expands only within strict limits.
6. **Compile and render** (`PdfBuilderService`): compiles PDF and verifies output.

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
    - `TailoringEngineService` (strict targeted edits, keyword alignment, minimal bullet rewrites)
    - `TailoringProtocolService` (policy + workflow constants)
    - `LayoutConstantsService` + `PageCalibrationService` (layout calibration)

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
  "job_description": "Looking for Java Spring Boot engineer with Docker and AWS",
  "source_resume_latex": "% optional full source LaTeX"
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

### POST `/parse-resume-pdf`

Multipart form fields:

- `resume_pdf` (required, PDF file)

Response:

```json
{
  "resume": {
    "name": "...",
    "skills": ["..."]
  },
  "extractedText": "..."
}
```

If PDF parsing fails semantically, API returns guidance:
`Cannot read "<file>.pdf" (this model does not support pdf input). Use source_resume_latex, resume JSON, or extracted text path.`

Example response:

```json
{
  "pdfUrl": "/files/<token>/resume.pdf",
  "outputId": "<uuid>",
  "latexSource": "\\documentclass...",
  "matchedKeywords": ["java", "spring boot"],
  "missingKeywords": ["docker", "aws"],
  "tailoringMode": "targeted-minimal-edits",
  "policy": "You are a professional resume tailoring agent...",
  "protocolSteps": ["STEP 1 ...", "STEP 2 ..."],
  "layoutConstants": {"fontSizePt": "10.5"},
  "layoutRationale": ["..."],
  "calibrationActions": ["..."],
  "coverageReport": ["[PRESENT] java", "[MISSING] kubernetes"]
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
