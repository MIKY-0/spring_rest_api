---
name: github-pr
description: "Use when the user asks for a pull request title or body, requests a PR draft for review, or asks to open a GitHub pull request for this project."
---

# GitHub PR 생성

브랜치의 커밋과 변경사항을 읽고 한글로 PR을 작성한다. GitHub에 PR을 열어 달라고 요청받으면 `gh`를 사용한다. GitHub에 올리는 임시 PR은 `--draft`를 사용한다. 제목이나 본문 초안만 요청받으면 로컬에서 작성해 보여준다.

## 대상과 변경 확인

1. `git remote get-url origin`으로 저장소가 `github.com/MIKY-0/spring_rest_api`인지 확인한다. 사용자가 지정한 기준 브랜치를 우선하며, 기본 기준은 `main`이다. 작업 브랜치는 별도 지정이 없으면 현재 브랜치다. 두 브랜치가 같거나 기준을 알 수 없으면 PR 생성 전에 확인한다.
2. `git status --short --branch`로 작업 중인 변경과 브랜치를 확인한다. 실제 PR을 생성할 때는 원격 기준을 조회하거나 가져온다. `git log <원격-기준>..<작업-브랜치>`, `git diff --stat <원격-기준>...<작업-브랜치>`, `git diff <원격-기준>...<작업-브랜치>`로 PR에 포함될 커밋과 변경을 확인한다. 초안은 로컬에서 확인 가능한 원격 추적 브랜치를 사용하고 현재 기록을 기준으로 했음을 표시한다.
3. 커밋하지 않은 변경은 PR에 포함되지 않는다. 스테이징과 커밋은 별도 요청이 있을 때 수행한다. Java 변경에서 새로 추가하거나 수정한 어노테이션을 발견하면 위치를 알려주고 PR 생성을 보류한다. 코드 예시에 어노테이션을 사용하지 않는다.

## 제목과 본문 작성

- 제목은 변경의 핵심을 한 줄로 요약한다. 본문은 저장소에 PR 템플릿이 있으면 그 구조를 따른다. 기본 구조는 `변경 내용`, `검증`, `관련 이슈`다.
- 검증에는 실제로 실행한 명령과 결과를 적는다. 실행하지 않은 검증은 미실행으로 표시한다.
- 연결할 이슈 번호를 알면 `관련 이슈: #번호`를 적는다. 이 PR로 이슈를 닫아 달라는 요청이 있고 변경 범위가 이슈를 충족하면 `Closes #번호`를 사용한다.

## 원격에 PR 열기

1. `Get-Command gh`와 `gh auth status --active --hostname github.com`으로 CLI와 인증을 확인한다. Windows에서 PATH에 없다면 기본 설치 경로인 `C:\Program Files\GitHub CLI\gh.exe`를 확인한다.
2. `gh pr list`에 `--repo`, `--base`, `--head`, `--state open`을 전달한다. 같은 브랜치 조합의 열린 PR이 있으면 해당 링크를 돌려준다. 원격 기준과 비교할 커밋이 없으면 결과를 알려준다.
3. 실제 생성 요청을 받았고 작업 브랜치의 커밋이 원격에 없으면 확인한 브랜치만 `git push origin <작업-브랜치>`로 푸시한다. 원격과 기록이 갈라졌거나 푸시가 거절되면 이유를 알린다. 강제 푸시는 사용하지 않는다.
4. 제목은 단일 인자로 넘기고 본문은 UTF-8 임시 파일에 써서 다음 명령으로 생성한다. 파일은 사용 후 정리한다.

   ```powershell
   gh pr create --repo 'github.com/MIKY-0/spring_rest_api' --base $prBase --head $prHead --title $prTitle --body-file $prBodyPath
   ```

5. 생성된 PR 링크와 제목, 기준 및 작업 브랜치를 알려준다. 생성 여부가 모호하면 같은 브랜치 조합의 열린 PR을 확인한 뒤에만 재시도한다.
