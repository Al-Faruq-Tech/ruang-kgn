# BookDetailScreen UI Modernization

Modernize BookDetailScreen to match the premium coffee-themed design of HomeScreen using glassmorphism, gradients, and soft shadows.

## Design Reference

![Book Detail Screen Design](/home/umarullah/.gemini/antigravity/brain/66144e29-e1c4-44f2-af26-b175d4732b3a/book_detail_screen_design_1769227153485.png)

## Proposed Changes

### UI Screens

#### [MODIFY] [BookDetailScreen.kt](file:///home/umarullah/bismillah-uje/app/src/main/java/com/ujereading/app/ui/screens/BookDetailScreen.kt)

**1. Scaffold Background**
- Change `containerColor = Color.White` → `containerColor = BackgroundHomeLight`

**2. BookDetailTopBar (~line 283-369)**
- Add warm gradient background (cream to white)
- Enhance back/menu buttons with `GlassSurface` background
- Add subtle shadow with coffee-colored spotColor

**3. BookHeaderSection (~line 373-453)**
- Add gradient background behind the section
- Enhance book cover shadow: `spotColor = PrimaryCoffee.copy(alpha = 0.4f)`
- Author badge with `HighlightLatte` accent

**4. BookStatsSection (~line 455-514)**
- Already has good glassmorphism styling ✅
- Minor: Ensure gradient background matches HomeScreen

**5. BookActivitySection (~line 539-570)**
- Add glassmorphism card wrapper
- Icon backgrounds with subtle gradients

**6. Tab Row (~line 169-216)**
- Change indicator color to `HighlightLatte`
- Add gradient underline effect

**7. BookDetailBottomBar (~line 714-850+)**
- Change `Surface color = Color.White` → glassmorphism background
- Add gradient to "Mulai Membaca" button
- Use `ProgressGradientStart`/`ProgressGradientEnd` for button gradient

---

## Verification Plan

### Build Test
```bash
cd /home/umarullah/bismillah-uje && ./gradlew assembleDebug
```
This will verify:
- No compile errors
- All imports resolved
- Theme colors exist

### Manual Verification
1. Run app on emulator/device
2. Navigate to any book detail page
3. Visually verify:
   - Warm cream background (not white)
   - Book cover has enhanced shadow
   - Stats cards have gradient background
   - Bottom button has gradient
   - Overall matches HomeScreen aesthetic
