# ATS Secret Removal & GitHub Push Fix - TODO

## [x] 1. Files Updated (Completed by BLACKBOXAI)

## [ ] 2. User Setup (Do these locally)
- Create `src/main/resources/google-credentials.json` with your Google service account JSON
- Set env vars:
  ```
  export OPENAI_API_KEY=sk-your-key-here
  # Optional DB:
  export SPRING_DATASOURCE_PASSWORD=your-db-pass
  ```
- Test app: `mvn spring-boot:run`

## [ ] 3. Git Cleanup & Push
```
rm -rf .git
git init
git add .
git commit -m "Clean initial commit - secrets removed"
git remote add origin https://github.com/damnsunnyy/resume_ats.git
git branch -M main
git push -u origin main
```

## Progress Tracking
- Mark [x] as you complete sections
- App will now push to GitHub without secret blocks!
