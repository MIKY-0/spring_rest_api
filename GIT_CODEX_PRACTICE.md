# Codex 스킬과 GitHub CLI 복습

- 프로젝트 폴더 `C:\hsh\my_work\blog`
- GitHub 저장소 [MIKY-0/spring_rest_api](https://github.com/MIKY-0/spring_rest_api)
- 아래 **PowerShell** 예시는 터미널에서 실행한다. **Codex 입력창** 예시는 `codex`를 실행한 뒤 열린 대화 화면에 입력한다.

## 1. CLI 설치와 실행

### Codex CLI

처음 물어본 명령은 Codex CLI 설치 명령이다. `irm`으로 OpenAI 설치 스크립트를 내려받고 `iex`로 실행한다. 이번 작업에서는 이미 `codex.exe`가 확인되어 이 설치 명령을 실행하지 않았다.

```powershell
powershell -ExecutionPolicy Bypass -c "irm https://chatgpt.com/codex/install.ps1 | iex"
```

프로젝트에 들어가 Codex CLI를 실행한다.

```powershell
Set-Location 'C:\hsh\my_work\blog'
codex --version
codex
```

함께 물어본 `New-Item -ItemType Directory -Force "$HOME\.githooks"`는 사용자 홈에 Git 훅용 폴더를 만드는 명령이다. 폴더 생성만으로 Git 훅이 활성화되지는 않는다. 이 프로젝트의 스킬을 만들 때는 아래의 `.agents\skills` 경로를 사용했다.

### GitHub CLI

이슈 등록 과정에서 `gh`가 없어 Windows에 GitHub CLI **2.106.0**을 설치했다. 설치 직후 현재 터미널에서 `gh`가 검색되지 않아 설치된 실행 파일의 전체 경로를 사용했다. 새 PowerShell을 열면 먼저 `gh --version`으로 확인할 수 있다.

```powershell
winget install --id GitHub.cli --exact --source winget --accept-source-agreements --accept-package-agreements
gh --version
gh auth login --hostname github.com --git-protocol https --web
gh auth status --active --hostname github.com
```

로그인 명령이 표시하는 일회용 코드를 GitHub 기기 인증 화면에 입력하고 승인한다. 이번에는 `MIKY-0` 계정으로 로그인했다.

## 2. 프로젝트에 스킬 등록하기

처음에는 `.agents` 폴더가 없었다. 프로젝트 폴더에서 아래 명령을 실행하면 필요한 폴더를 한 번에 만들 수 있다. `rest-api-study`는 당시 설명에 사용한 예시 이름이다.

```powershell
Set-Location 'C:\hsh\my_work\blog'
New-Item -ItemType Directory -Force -Path '.agents\skills\rest-api-study'
```

스킬별 폴더에 `SKILL.md`를 UTF-8로 저장한다. 처음에 `name`과 `description`을 쓰고, 그 아래에 Codex가 따를 절차를 적는다.

```markdown
---
name: rest-api-study
description: Spring Boot REST API 교재의 특정 장을 요약하거나 실습을 설명할 때 사용한다.
---

- 사용자가 지정한 장의 범위를 따른다.
- 핵심 개념을 요청과 응답 예시로 설명한다.
```

Codex CLI 입력창에서 `/skills`로 목록을 열거나 `$스킬이름`으로 호출한다. 커밋 스킬이 `/commit` 검색에 나타나지 않았을 때 사용한 이름은 `$git-commit`이었다. 새 스킬이 목록에 보이지 않으면 프로젝트 폴더에서 Codex를 다시 실행한다.

## 3. 실제로 요청한 작업

| 이 대화에서 부탁한 내용 | 만든 스킬과 결과 |
| --- | --- |
| Git 변경사항을 분석하고 커밋 메시지를 자동으로 작성하는 스킬을 만들어줘. 어노테이션 사용은 금지. | [git-commit](.agents/skills/git-commit/SKILL.md). 스테이징된 변경을 우선 분석하고, 기본 메시지 형식은 `type: 한국어 요약`을 사용한다. 추가되거나 수정된 Java 어노테이션이 커밋에 포함되면 위치를 알리고 커밋을 보류한다. |
| `.agents\skills\git-commit 커밋` | 커밋 스킬 파일 한 개를 로컬에 커밋했다. `77d48ce`의 제목은 `chore: Git 커밋 메시지 작성 스킬 추가`다. |
| `gh`로 이 프로젝트에 이슈를 등록하는 스킬을 만들어줘. | [github-issue](.agents/skills/github-issue/SKILL.md). 제목과 본문을 한글로 만들고, 등록을 요청하면 `gh issue create`로 올린다. |
| 이슈 등록 기본 JPA 설정이라고 작업을 진행해줘. 질의응답은 전부 한글로 처리해줘. | `gh`로 [#1 기본 JPA 설정](https://github.com/MIKY-0/spring_rest_api/issues/1)을 등록했다. Spring Data JPA, 개발용 H2, 테스트 확인을 이슈에 적었다. |
| 브랜치 생성하는 스킬 만들어줘. | [git-branch](.agents/skills/git-branch/SKILL.md). 기준을 지정하지 않으면 현재 커밋을 사용한다. 전환과 푸시는 요청에 따라 실행한다. |
| 이후 PR 생성하는 스킬도 만들어줘. | [github-pr](.agents/skills/github-pr/SKILL.md). 작업 브랜치의 커밋을 기준 브랜치와 비교해 PR 제목과 본문을 작성한다. 생성 요청을 받으면 `gh`로 PR을 연다. |

## 4. 다음에 연습할 순서

### 1단계. 변경사항을 읽고 커밋 메시지만 받아보기

Codex 입력창

```text
$git-commit 현재 변경사항을 읽고 커밋 메시지만 만들어줘
```

스테이징된 변경이 없을 때는 작업 중인 파일에서 초안을 작성한다. 실제 커밋을 연습할 때는 앞서 `.agents\skills\git-commit 커밋`이라고 했던 것처럼 커밋할 파일을 명시한다. PowerShell에서 `git status --short`, `git diff --cached`, `git log -1 --oneline`으로 상태를 확인한다.

### 2단계. 이슈 초안 만들고 등록 절차 복습하기

Codex 입력창

```text
$github-issue 기본 JPA 설정 이슈의 제목과 본문 초안만 만들어줘
```

새 작업을 실제로 올릴 때는 `$github-issue <새 작업 내용> 이슈로 등록해줘`라고 요청한다. 기본 JPA 설정은 이미 1번 이슈로 등록되어 있으므로 복습할 때는 위의 초안 요청을 사용한다. PowerShell에서 등록된 이슈를 직접 볼 수 있다.

```powershell
gh issue view 1 --repo MIKY-0/spring_rest_api
```

스킬에서 실제 등록에 사용하는 명령은 `gh issue create --repo MIKY-0/spring_rest_api --title <제목> --body-file <본문파일>`이다. 여러 줄 본문은 UTF-8 파일로 전달한다.

### 3단계. 이슈에 맞는 작업 브랜치 만들기

Codex 입력창

```text
$git-branch 이슈 #1 기본 JPA 설정 작업용 브랜치 만들고 전환해줘
```

예시 브랜치 이름은 `chore/1-jpa-setup`이다. 전환 전에 `git status --short --branch`로 작업 중인 파일을 확인한다. 커밋하지 않은 변경은 브랜치를 전환할 때 함께 따라갈 수 있다.

### 4단계. 커밋한 작업으로 PR 만들기

작업 브랜치에 변경을 커밋한 뒤 Codex 입력창에서 PR 제목과 본문부터 작성해 본다.

```text
$github-pr 이슈 #1 작업 브랜치의 변경을 main과 비교해서 PR 제목과 본문만 작성해줘
```

내용을 검토한 뒤 실제로 올리려면 아래처럼 요청한다. 실제 PR 생성에는 작업 브랜치의 원격 푸시가 필요할 수 있다. GitHub에 임시 PR로 열려면 요청에 `Draft PR`을 명시한다.

```text
$github-pr chore/1-jpa-setup 브랜치의 변경을 main으로 병합하는 PR을 생성해줘. 관련 이슈는 #1이야.
```

## 작성 시점의 상태

2026-11-30 기준으로 [기본 JPA 설정 이슈 #1](https://github.com/MIKY-0/spring_rest_api/issues/1)을 등록했다. 게시글·사용자 클래스와 초기 데이터 파일의 뼈대를 커밋한 뒤, 이 세 파일을 `chore/jpa-scaffold` 브랜치에 담아 [PR #2](https://github.com/MIKY-0/spring_rest_api/pull/2)로 올렸다. PR #2는 원격 `main`에 병합됐다. 이때 작업 중이던 JPA 설정과 구현은 로컬에 보관했다.
