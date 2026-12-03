# DARK GPT XT — Android AI starter

A starter MVP for an Android AI assistant with:
- Kotlin + Jetpack Compose UI
- Firebase Authentication hooks (email/password)
- Node.js HTTPS-ready backend proxy for an OpenAI-compatible AI API
- Google Play Billing integration point for a monthly `premium_monthly` subscription priced at USD 5 in Play Console

## Important
This is source code, not a published app. You must configure Firebase, your AI provider, Google Play Console, signing, and server hosting before real users can use it. Never put an AI API key in the Android app.

## 1) Configure Firebase
1. Create a Firebase project and register Android package `com.darkgptxt.app`.
2. Download `google-services.json` and place it in `app/`.
3. Enable Authentication > Email/Password.
4. Add your SHA fingerprints in Firebase when using Google sign-in later.
5. The app now includes email/password sign-up, sign-in, and sign-out screens. Firebase Auth is required for these screens to work.

## 2) Configure the AI backend
```bash
cd server
cp .env.example .env
# edit .env and set AI_API_KEY
npm install
npm start
```
Deploy behind HTTPS. Set `AI_BASE_URL` and `AI_MODEL` for your provider. Do not expose the server's secret key.

## 3) Android setup
Open this folder in Android Studio. Update `BASE_URL` in `app/src/main/java/com/darkgptxt/app/data/ApiClient.kt` to your HTTPS backend URL.
Add Firebase `google-services.json` before building.

## 4) Monthly subscription
In Google Play Console:
- Create a subscription product with product ID `premium_monthly`.
- Set the monthly base plan price to USD 5 (availability and local currency conversion depend on Play).
- Configure license testers.
- Complete the Billing Library integration and server-side purchase verification before production.
The app includes a billing launch point; do not grant Premium based only on a client-side boolean. Verify purchase tokens on your backend with Google Play Developer API.

## Safety and privacy
- Add privacy policy, terms, account deletion, data retention rules, and support contact before release.
- Add rate limits, abuse controls, and monitoring to the backend.
- Do not use this app to access accounts or systems without authorization.


## Integrated assistant profile
The supplied prompt file has been distilled into `server/system_prompt.txt` and is loaded by the backend as the assistant's system message. The integration keeps its useful preferences—direct Arabic-first communication, structured technical answers, complete coding help, defensive security, and project continuity—while excluding instructions that attempt to override platform safeguards or enable credential theft, spyware, unauthorized access, evasion, or physical harm.

Edit `server/system_prompt.txt` to adjust the product's assistant behavior. Restart/redeploy the Node.js server after changing it.
