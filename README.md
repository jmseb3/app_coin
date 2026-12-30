# <개인 프로젝트>
>인기몰이 중인 코인 계산기 만들기

# 다운로드 링크
- [구글다운로드](https://play.google.com/store/apps/details?id=com.wonddak.coinaverage) 

## Google Play 배포

GitHub 저장소의 **Settings → Secrets and variables → Actions**에서 다음 시크릿을 등록합니다.

| 이름 | 값 |
| --- | --- |
| `UPLOAD_KEYSTORE_BASE64` | Play Console에 등록된 업로드 키의 JKS 파일을 Base64로 인코딩한 값. 키 별칭은 기존 서명 설정에 맞춰 `coin`을 사용합니다. |
| `STORE_PASSWORD` | JKS 비밀번호 |
| `KEY_PASSWORD` | `coin` 별칭의 비밀번호. JKS 비밀번호와 같으면 생략합니다. |
| `PLAY_SERVICE_ACCOUNT_JSON` | Google Play Developer API가 활성화된 프로젝트의 서비스 계정 키 JSON 원문. Play Console에서 앱 `com.wonddak.coinaverage`에 선택한 트랙의 배포 권한을 부여합니다. |

여러 앱의 키가 같은 JKS에 있다면 `coin` 별칭만 새 파일로 내보내세요. macOS에서는 프로젝트 루트에서 아래 명령을 실행하면 마지막 명령이 Base64 값을 클립보드에 복사합니다. 새 파일은 저장소 밖에 보관하고 비밀번호는 명령 실행 중 프롬프트에 입력합니다.

```sh
keytool -importkeystore -srckeystore keystore/myappkey.jks -srcalias coin \
  -destkeystore "$HOME/coin-upload.jks" -deststoretype JKS
base64 -i "$HOME/coin-upload.jks" | tr -d '\n' | pbcopy
```

`UPLOAD_KEYSTORE_BASE64`에 복사한 값을 붙여 넣고, `STORE_PASSWORD`에는 새 파일의 비밀번호를 입력합니다. 키 비밀번호가 다르면 `KEY_PASSWORD`도 등록합니다. 서비스 계정 JSON은 Base64 변환 없이 등록합니다.

기본 브랜치에 워크플로가 반영되면 **Actions → Deploy to Google Play → Run workflow**에서 배포할 브랜치와 Play Console에서 사용한 버전 코드보다 큰 `version_code`를 입력합니다. 기본 트랙은 `internal`입니다. 공개 배포에는 `production`을 선택합니다. 단위 테스트를 통과하면 서명된 AAB와 난독화 매핑 파일을 올립니다. 공개 시점은 Play 심사와 게시 설정에 따릅니다. [Play Developer API 설정](https://developers.google.com/android-publisher/getting_started)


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

