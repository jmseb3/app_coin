# <개인 프로젝트>
>인기몰이 중인 코인 계산기 만들기

# 다운로드 링크
- [구글다운로드](https://play.google.com/store/apps/details?id=com.wonddak.coinaverage) 

## Google Play 배포

`main` 브랜치에서만 배포할 수 있습니다. **Actions → Android Google Play → Run workflow**에서 실행합니다.

- `build_number`는 선택 사항입니다. 비우면 `app/build.gradle.kts`의 `versionCode`를 사용합니다. 이미 Play에 올린 번호라면 기존 최대값보다 큰 번호를 입력하세요. 입력값은 이번 빌드에만 적용됩니다.
- 기본 트랙 `internal`은 내부 테스트용입니다. `production`은 프로덕션 출시를 요청하며 실제 공개 시점은 Play 심사와 게시 설정에 따릅니다.
- 단위 테스트와 서명 검증을 통과한 AAB와 `mapping.txt`를 업로드합니다. 스토어 설명과 이미지는 변경하지 않습니다. Play 업로드가 실패해도 생성된 파일은 실행 화면의 **Artifacts**에 7일간 보관됩니다.

### GitHub Actions Secrets

저장소 **Settings → Secrets and variables → Actions**에 등록합니다. 기존 이름으로 등록했다면 중복 등록할 필요가 없습니다. 새 이름의 값을 우선합니다.

| 권장 이름 | 기존 이름 | 값 |
| --- | --- | --- |
| `ANDROID_KEYSTORE_BASE64` | `UPLOAD_KEYSTORE_BASE64` | 이 앱의 Play 업로드 키가 들어 있는 JKS 파일을 Base64로 인코딩한 값 |
| `ANDROID_KEYSTORE_PASSWORD` | `STORE_PASSWORD` | JKS 비밀번호 |
| `ANDROID_KEY_ALIAS` | — | 키 별칭. 생략 시 `coin` |
| `ANDROID_KEY_PASSWORD` | `KEY_PASSWORD` | 키 비밀번호. JKS 비밀번호와 같으면 생략 가능 |

macOS에서 프로젝트 루트에서 다음 명령을 실행합니다. 기본 원본은 `keystore/myappkey.jks`이며 다른 JKS 경로를 첫 번째 인자로 지정할 수 있습니다.

```sh
./keystore/encode-upload-key.sh
```

원본 비밀번호와 GitHub용 새 비밀번호를 입력하면 스크립트가 `coin` 키만 임시 JKS로 분리하고 Base64 값을 클립보드에 복사합니다. `ANDROID_KEYSTORE_BASE64`에 붙여넣은 뒤 클립보드를 비우세요. 새 비밀번호는 JKS와 키에 공통으로 적용되므로 `ANDROID_KEYSTORE_PASSWORD`에만 등록하면 됩니다. 기존 `ANDROID_KEY_PASSWORD` 또는 `KEY_PASSWORD`가 있다면 같은 값으로 맞추세요.

### GitHub Actions 임시 인증

빌드가 끝나면 [Google 인증 액션](https://github.com/google-github-actions/auth)이 GitHub OIDC로 임시 인증 파일을 만들고 Fastlane에 경로를 전달합니다. 서비스 계정 키 JSON은 GitHub Secrets에 등록하지 않습니다.

**Settings → Secrets and variables → Actions → Variables**에 다음 두 값을 설정합니다.

| 이름 | 값 |
| --- | --- |
| `GCP_WORKLOAD_IDENTITY_PROVIDER` | `projects/798501674945/locations/global/workloadIdentityPools/app-coin-github/providers/app-coin` |
| `GCP_SERVICE_ACCOUNT_EMAIL` | `app-coin-uploader@pc-api-7288219721338028565-21.iam.gserviceaccount.com` |

GCP 제공자는 `jmseb3/app_coin`의 `main`에서 `.github/workflows/deploy-google-play.yml`을 수동 실행할 때만 인증을 허용합니다. [Google Play Developer API](https://developers.google.com/android-publisher/getting_started)를 활성화하고 Play Console에서 서비스 계정에 `com.wonddak.coinaverage`의 해당 트랙 출시 권한을 부여합니다.

### 로컬에서 업로드 없이 빌드

Ruby 3.3과 Bundler, JDK 25, Android SDK 37.1을 사용합니다. [로컬 서명 설정](keystore/README.md)에 맞춰 `local.properties`를 준비하고 프로젝트 루트에서 실행합니다.

```sh
bundle install
bundle exec fastlane android build
```

빌드 번호를 지정하려면 `BUILD_NUMBER=33 bundle exec fastlane android build`처럼 실행합니다. 결과는 `app/build/outputs/bundle/release/app-release.aab`에 생성됩니다. 로컬 서명 비밀번호가 설정돼 있으면 이 앱의 기존 `coin` 별칭을 사용합니다.

### 기존 키가 있는 경우에만 로컬 Fastlane으로 배포

Play Console의 **사용자 및 권한**에서 서비스 계정에 이 앱의 출시 권한이 있는지 확인합니다. 아래 JSON 경로는 저장소 외부의 실제 키 파일 경로로 바꾸세요. GitHub Actions에 등록한 Secret은 로컬에서 자동으로 불러오지 않습니다.

내부 테스트에 업로드하려면 다음 명령을 사용합니다.

```sh
PLAY_STORE_SERVICE_ACCOUNT_JSON="$(cat "$HOME/keys/coin-play.json")" bundle exec fastlane android internal
```

내부 테스트를 통과한 동일한 번들은 Play Console에서 프로덕션으로 승격하세요. 아래 명령은 **새 번들을 프로덕션에 직접 출시**할 때만 사용합니다. 이미 업로드한 버전 코드는 재사용할 수 없습니다.

```sh
PLAY_STORE_SERVICE_ACCOUNT_JSON="$(cat "$HOME/keys/coin-play.json")" bundle exec fastlane android production
```

# 실행 화면
![1](https://user-images.githubusercontent.com/63912638/131365522-06620291-48ac-424a-b1cd-96c43fdbb502.png)
![2](https://user-images.githubusercontent.com/63912638/131365525-c59a9d38-c477-4625-9c23-ad4149797f48.png)
![3](https://user-images.githubusercontent.com/63912638/131365529-cef4e628-c3c2-4c54-9ffb-d2e7216c9102.png)  
![4](https://user-images.githubusercontent.com/63912638/131365532-d5de04bc-f872-4847-b3f4-518ac7c939a7.png)
![5](https://user-images.githubusercontent.com/63912638/131365534-8dc50555-2bd7-42c0-9ce4-faa0422d804d.png)
![6](https://user-images.githubusercontent.com/63912638/131365538-0dfa9225-a2a0-4f31-81b1-6776f10001b3.png)

# 업데이트 내역   
[23/12/08 업데이트] 
Compose 리팩토링 및 리뉴얼
> 앱사이즈 8MB > 3MB
> 실시간 시세 기능 제거
[21/09/06 업데이트]  
<img src = "https://user-images.githubusercontent.com/63912638/132285174-6afc41b7-ec55-4b37-8567-4d8ce1f8b51f.png" width="50%" height="50%">  
> 화면 구성 수정
> KRW/BTC/USDT 시장구분가능
---
[21/08/31 업데이트]  
<img src = "https://user-images.githubusercontent.com/63912638/131496561-47976cb7-3c2b-4ae0-913e-aaf0746ba29a.png" width="50%" height="50%">
> Retrofit 이용 하여 실시간 정보 불러오기 기능  
> 필터링기능으로 편하게 검색 

