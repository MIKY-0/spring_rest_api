---
name: github-issue
description: "Use when the user asks to draft or create a GitHub issue for this project, including bug reports, feature requests, and maintenance tasks."
---

# GitHub 이슈 등록

이 프로젝트의 GitHub 저장소에 등록할 이슈를 작성한다. 이슈 등록을 요청받으면 GitHub CLI인 `gh`로 등록한다.

## 대상 확인

- `git remote get-url origin`으로 저장소를 확인한다. 현재 대상은 `github.com/MIKY-0/spring_rest_api`다. 원격 주소가 이 대상과 다르거나 대상이 모호하면 등록 전에 확인한다.
- 이슈 초안만 요청받으면 제목과 본문을 보여준다. 등록이 명시된 경우에만 아래 등록 절차를 수행한다.

## 제목과 본문 작성

- 사용자가 제공한 내용과 관련 코드·테스트를 읽고, 이슈 하나에 작업 하나를 담는다. 사용자가 제목이나 본문을 지정했다면 유지하고, 별도 언어 요청이 없으면 한국어로 작성한다.
- 저장소에 해당 유형의 이슈 템플릿이 있으면 본문 구성에 반영한다. 템플릿이 없으면 버그는 재현 절차·현재 동작·기대 동작을, 기능이나 개선은 필요성·작업 범위·완료 조건을 적는다. 확인한 내용만 단정적으로 작성하며 비밀값과 개인 정보는 제외한다.
- Java 예시에는 어노테이션을 사용하지 않는다. 라벨, 담당자, 마일스톤은 사용자가 요청한 경우에만 지정한다.

## gh로 등록

1. `Get-Command gh`로 CLI 사용 가능 여부를 확인하고 `gh auth status --active --hostname github.com`으로 활성 계정을 확인한다. CLI가 없거나 인증이 필요하면 이유와 준비 방법을 알려준다.
2. 제목을 단일 인자로 전달하고, 본문은 UTF-8 임시 Markdown 파일에 저장한다. 프로젝트 디렉터리 밖에 임시 파일을 두고 사용 후 정리한다.
3. PowerShell에서 제목 문자열과 본문 경로를 각각 변수에 담고 아래 명령으로 등록한다.

   ```powershell
   gh issue create --repo 'github.com/MIKY-0/spring_rest_api' --title $issueTitle --body-file $issueBodyPath
   ```

4. 반환된 이슈 URL과 제목을 사용자에게 알려준다. 명령이 실패했는데 생성 여부가 모호하면 같은 제목의 이슈가 만들어졌는지 확인한 뒤에만 재시도한다.
