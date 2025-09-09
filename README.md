# Game 2D Platformer

Một game platformer 2D đơn giản được phát triển bằng Android Jetpack Compose.

## Tính năng

### 🎮 Gameplay
- **Nhân vật chính**: Nhân vật màu xanh có thể di chuyển trái/phải và nhảy
- **Thu thập đồng xu**: Thu thập tất cả đồng xu vàng để hoàn thành level
- **Tránh kẻ thù**: Tránh các kẻ thù màu đỏ để không bị mất máu
- **Hệ thống mạng sống**: 3 mạng sống, mất máu khi chạm kẻ thù
- **Hệ thống điểm số**: Ghi điểm khi thu thập đồng xu
- **Hệ thống level**: 9 level với độ khó tăng dần
- **3 mức độ khó**: Dễ, Trung bình, Khó với cấu hình khác nhau
- **Hệ thống mở khóa**: Hoàn thành level để mở khóa level tiếp theo
- **Giới hạn thời gian**: Một số level có giới hạn thời gian

### 🎨 Giao diện
- **Menu chính**: Màn hình bắt đầu với hướng dẫn
- **Màn hình chọn level**: Chọn level và độ khó với thông tin chi tiết
- **HUD**: Hiển thị điểm số, level, mạng sống, máu và thời gian
- **Điều khiển**: Nút di chuyển trái/phải và nút nhảy
- **Màn hình tạm dừng**: Có thể tạm dừng và tiếp tục game
- **Màn hình kết thúc**: Game Over và Victory screens với nút level tiếp theo

### 🏗️ Kiến trúc
- **MVVM Pattern**: Sử dụng ViewModel để quản lý logic game
- **Jetpack Compose**: UI được xây dựng hoàn toàn bằng Compose
- **Game Loop**: Vòng lặp game 60 FPS với coroutines
- **Collision Detection**: Hệ thống phát hiện va chạm cơ bản
- **Camera System**: Camera theo dõi nhân vật

## Cấu trúc dự án

```
app/src/main/java/com/example/game2d/
├── MainActivity.kt              # Activity chính
├── game/
│   ├── GameObject.kt           # Các class đối tượng game
│   ├── GameState.kt            # Quản lý trạng thái game
│   ├── GameViewModel.kt        # ViewModel cho game logic
│   ├── GameCanvas.kt           # Canvas vẽ game
│   └── GameUI.kt               # UI components
└── ui/theme/                   # Theme và styling
```

## Cách chơi

1. **Bắt đầu**: Chạm nút "Bắt đầu chơi" ở menu chính
2. **Chọn level**: Chọn level và độ khó ở màn hình chọn level
3. **Di chuyển**: Sử dụng nút ← và → để di chuyển trái/phải
4. **Nhảy**: Chạm nút ↑ để nhảy
5. **Mục tiêu**: Thu thập tất cả đồng xu vàng mà không chạm kẻ thù đỏ
6. **Thời gian**: Một số level có giới hạn thời gian
7. **Tạm dừng**: Chạm nút ⏸ để tạm dừng game

## Điều khiển

- **Nút trái (←)**: Di chuyển sang trái
- **Nút phải (→)**: Di chuyển sang phải  
- **Nút nhảy (↑)**: Nhảy lên cao
- **Nút tạm dừng (⏸)**: Tạm dừng/tiếp tục game

## Cơ chế game

### Vật lý
- **Trọng lực**: Nhân vật rơi xuống theo trọng lực
- **Nhảy**: Nhân vật có thể nhảy khi đang đứng trên nền đất hoặc platform
- **Va chạm**: Hệ thống phát hiện va chạm giữa các đối tượng

### Hệ thống điểm
- **Đồng xu**: +10 điểm mỗi đồng xu
- **Mạng sống**: 3 mạng sống ban đầu
- **Máu**: 100% máu, mất 20% khi chạm kẻ thù

### Level System
- **9 Level**: Từ level 1 đến 9 với độ khó tăng dần
- **3 Mức độ khó**: 
  - **Dễ (0.7x)**: Ít kẻ thù, chậm hơn, nhảy cao hơn
  - **Trung bình (1.0x)**: Cấu hình chuẩn
  - **Khó (1.5x)**: Nhiều kẻ thù, nhanh hơn, nhảy thấp hơn
- **Mở khóa level**: Hoàn thành level để mở khóa level tiếp theo
- **Cấu hình level**:
  - Level 1: 2 kẻ thù, 5 đồng xu, 4 platform, không giới hạn thời gian
  - Level 2: 3 kẻ thù, 8 đồng xu, 6 platform, 120 giây
  - Level 3: 4 kẻ thù, 12 đồng xu, 8 platform, 90 giây
  - Level 4+: Tăng dần theo công thức

### Game Objects
- **Platforms**: Các nền đất để nhân vật đứng
- **Kẻ thù**: Di chuyển qua lại, đổi hướng khi chạm biên
- **Đồng xu**: Xoay tròn, thu thập để ghi điểm

## Cài đặt và chạy

1. **Yêu cầu hệ thống**:
   - Android Studio Arctic Fox trở lên
   - Android SDK 35+
   - Kotlin 1.8+

2. **Cài đặt**:
   ```bash
   git clone <repository-url>
   cd game2D
   ```

3. **Build và chạy**:
   ```bash
   ./gradlew assembleDebug
   ```
   Hoặc mở project trong Android Studio và chạy trực tiếp.

## Phát triển thêm

### Thêm tính năng mới
- **Âm thanh**: Thêm âm thanh và nhạc nền
- **Hiệu ứng**: Thêm particle effects và animations
- **Level mới**: Tạo thêm nhiều level với độ khó khác nhau
- **Power-ups**: Thêm các vật phẩm tăng sức mạnh
- **Multiplayer**: Hỗ trợ chơi nhiều người

### Tối ưu hóa
- **Performance**: Tối ưu game loop và rendering
- **Memory**: Quản lý bộ nhớ tốt hơn
- **Battery**: Giảm tiêu thụ pin

## Công nghệ sử dụng

- **Android Jetpack Compose**: UI framework
- **Kotlin**: Ngôn ngữ lập trình chính
- **Coroutines**: Xử lý bất đồng bộ
- **Canvas API**: Vẽ 2D graphics
- **Material Design 3**: Design system

## Giấy phép

Dự án này được phát triển cho mục đích học tập và demo.

---

**Chúc bạn chơi game vui vẻ! 🎮**
