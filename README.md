# 노벨리더 (Novel Reader Lite)

[노벨피아](https://novelpia.com)를 **소설 읽기만** 남기고 가볍게 보는 개인용 안드로이드 앱입니다.
공식 앱처럼 웹사이트를 웹뷰로 띄우되, 소설과 상관없는 것은 받지도 보여주지도 않습니다.

> 노벨피아와 관계없는 비공식 개인 프로젝트입니다. 노벨피아 이용약관은 사용자 본인이 확인하고 지켜야 합니다.
> 로그인·결제·유료 회차 보호 장치는 건드리지 않습니다.

## 무엇이 다른가

| | 공식 앱 | 노벨리더 |
|---|---|---|
| 설치 파일 | 수 MB | 약 17KB |
| 앱 메모리(PSS, 갤럭시 Z 폴드3 측정) | 약 235MB | 약 160MB |
| 시작 화면 | 홈 | 플러스 |

**막는 것 (받지 않음)**
- 광고·추적 스크립트: 구글 태그·애널리틱스, 카카오 광고 픽셀, 큐노, ad4989, creativecdn, fwmrm, 페이스북 픽셀 등
- 웹 글꼴(휴대폰 기본 글꼴로 표시), 구글 번역, 로티 애니메이션
- 배너·이벤트·팝업용 이미지
- 노벨챗(chatple / chat.novelpia.com), 북(book.novelpia.com)

**숨기는 것 (화면에서 없앰)**
- 홈(앱을 켜면 바로 플러스, 홈·자유로 가면 플러스로 이동), 자유 탭
- 웹툰, 노벨챗, 놀이터(게임), 아레나(리뷰/팬아트), 굿즈샵, 이모티콘, 작가티콘
- 메인·플러스의 회전 배너, PD 추천픽, 노벨PICK, 우수 리뷰, 진행 중 이벤트
- 출석·일일퀘스트·교환소·이벤트 메뉴, 선물 아이콘, 앱 설치 안내
- 하단 바의 채팅·가운데 이벤트 캐릭터, 맨 아래 사이트 정보, 움직이는 등급 뱃지
- 모든 CSS 애니메이션, 슬라이드 자동 넘김

**가볍게 받는 것**
- 원본 PNG 표지(`_ori.file`, 장당 약 450KB)를 같은 표지의 WebP판(`_ori.wimg`, 약 20KB)으로 바꿔 받습니다.

## 설치

1. [Releases](../../releases)에서 `novel-reader.apk`를 휴대폰으로 받습니다.
2. 열어서 설치합니다. 처음이면 "출처를 알 수 없는 앱 설치"를 허용하라는 안내가 나옵니다.
3. 앱 목록의 **노벨리더**를 열고 노벨피아 계정으로 로그인합니다(공식 앱과 로그인은 따로).

공식 노벨피아 앱과 패키지 이름이 달라(`app.novelreader.lite`) 둘 다 설치해 둘 수 있습니다.

## 직접 빌드

Gradle 없이 SDK 명령만으로 빌드합니다.

필요한 것: JDK 17 이상, Android SDK의 `build-tools;35.0.0`, `platforms;android-35`

```bash
# 예: macOS
brew install openjdk@21 --cask android-commandlinetools
sdkmanager --sdk_root="$HOME/android-sdk" "platforms;android-35" "build-tools;35.0.0" "platform-tools"

export ANDROID_HOME="$HOME/android-sdk"
./build.sh                      # → build/novel-reader.apk
adb install -r build/novel-reader.apk
```

- 서명 키(`release.keystore`)가 없으면 처음 빌드할 때 새로 만듭니다. 키는 저장소에 올리지 않습니다.
  다른 키로 서명한 APK는 이미 설치된 앱 위에 덮어 설치되지 않으니, 그때는 지우고 다시 설치하세요.
- 키 위치·비밀번호는 `NOVELREADER_KEYSTORE`, `NOVELREADER_KS_PASS` 환경 변수로 바꿀 수 있습니다.
- `DEBUG=1 ./build.sh` 로 빌드하면 PC 크롬의 `chrome://inspect`에서 앱 화면을 들여다볼 수 있습니다.

## 빼거나 되살리고 싶을 때

| 바꿀 것 | 파일 |
|---|---|
| 화면에서 숨길 요소(CSS 선택자, 메뉴 글자) | `assets/clean.js` |
| 아예 받지 않을 주소(광고·추적·이미지) | `MainActivity.java`의 `BLOCK_HOSTS`, `BLOCK_PARTS`, `BLOCK_IMAGES` |
| 들어가지 못하게 할 화면 | `MainActivity.java`의 `BLOCK_PAGES` |
| 시작 화면 | `MainActivity.java`의 `HOME` |

고친 뒤 `./build.sh` → `adb install -r build/novel-reader.apk`.

## 구조

```
AndroidManifest.xml                         화면 1개, 인터넷 권한 1개
src/app/novelreader/lite/MainActivity.java  웹뷰 + 요청 차단 + 표지 WebP 교체 + 메뉴 이동 차단
assets/clean.js                             페이지마다 넣는 화면 정리 스크립트
build.sh                                    javac → d8 → aapt2 → zipalign → apksigner
```

라이브러리를 하나도 쓰지 않습니다(안드로이드 기본 WebView만 사용). 최소 Android 11(API 30).

## 알려진 한계

- 사이트 구조가 바뀌면 일부 요소가 다시 보일 수 있습니다. `assets/clean.js`에 선택자를 더하면 됩니다.
- 화면 정리는 페이지가 그려진 직후에 적용돼, 아주 잠깐 원래 요소가 보였다 사라질 수 있습니다.
- 소설 뷰어 화면은 아직 따로 정리하지 않았습니다.
