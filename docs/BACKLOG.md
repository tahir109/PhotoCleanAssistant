# PhotoClean Assistant - Development Backlog

## Phase 1: Foundation & UI Mockups (Current)
- [x] Initial Android project setup (Compose, Navigation, Theme)
- [x] Define Core Models (`MediaItem`, `PhotoCluster`)
- [x] Implement Mock State for UI development
- [x] Build Login/Landing Screen (Trust-focused)
- [x] Build Dashboard (Summary + Cluster list)
- [ ] **[NEXT]** Build Side-by-Side Comparison Screen (The "Review" experience)
- [ ] Build Scanning Progress & Configuration Screen

## Phase 2: Data & Logic
- [ ] Implement `PhotoRepository` with Mock Data source
- [ ] Develop Similarity Logic (Initial: Filename + Size + Resolution match)
- [ ] Implement Scan Pipeline (Worker/Service to process batches)
- [ ] Add Room database for metadata caching and scan history

## Phase 3: Google Integration
- [ ] Setup Google Cloud Console Project
- [ ] Implement Google OAuth 2.0 (Metadata & Thumbnail scopes only)
- [ ] Integrate Google Photos Library API (List items, fetch thumbnails)
- [ ] Implement "Deep Link to Delete" (Handing off to the official app)

## Phase 4: Polish & Safety
- [ ] Add "Explanation Tooltips" for why a photo is marked as lower quality
- [ ] Implement Cleanup History (Undo window / Log)
- [ ] Prevention Tips UI (WhatsApp, Low-res warnings)
- [ ] Final UI/UX Polish & Animations

## Phase 5: Testing & Release
- [ ] Unit tests for Clustering logic
- [ ] Playwright E2E tests for the Demo layer
- [ ] Beta APK generation
