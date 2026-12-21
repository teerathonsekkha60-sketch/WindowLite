# LiteWin บน fork นี้

repo นี้เป็น fork ของ Winlator v11.3 ซึ่งเก็บโค้ดแอปไว้ใน submodule `app` (ชี้ไป `brunodev85/winlator-app`)
เราจึง **ไม่แก้ submodule ตรง ๆ** แต่เก็บส่วนที่เพิ่มไว้ในโฟลเดอร์ `litewin/` แล้วให้ GitHub Actions ใส่ทับตอน build:

| โฟลเดอร์ | หน้าที่ |
|---|---|
| `litewin/overlay/` | ไฟล์ Java ใหม่ที่ copy เข้า `app/app/` ตอน build (`GpuClassifier`, `ProfileResolver`, `LiteProfile`) |
| `litewin/patches/` | patch เล็ก ๆ ที่แก้ไฟล์เดิมของ Winlator (ตอนนี้แก้ `ContainerDetailFragment.java` ~10 บรรทัด) |
| `litewin/test/` | เช็กตรรกะเลือก driver บน JVM เฉย ๆ รันใน workflow ก่อน build |
| `litewin/shell/` | โค้ด Compose (Taskbar/Start/ResourceGovernor) **ยังไม่ได้ต่อเข้า build** |

## สิ่งที่เปลี่ยนในแอปตอนนี้
เมื่อกดสร้าง Container ใหม่ ค่าเริ่มต้นจะถูกเลือกจาก GPU/RAM/จอของเครื่อง:

| GPU | Driver | DX wrapper |
|---|---|---|
| Adreno 6xx ขึ้นไป | Turnip + Gladio | DXVK |
| Mali Valhall+ (G57/G77/G78/G610/G710/G715 ฯลฯ), Immortalis, Xclipse | Vortek + Gladio | DXVK |
| Mali Bifrost (G31/G51/G52/G71/G72/G76), Mali-T, Adreno เก่า, PowerVR, ไม่รู้จัก | Vortek + Gladio | WineD3D |

ความละเอียดเริ่มต้น 540p (RAM < 4.5 GB หรือ GPU อ่อน) หรือ 720p คำนวณความกว้างตามสัดส่วนจอจริง
ผู้ใช้ยังแก้เองได้ในหน้าตั้งค่าเหมือนเดิม และ Container ที่มีอยู่แล้วไม่ถูกแตะ

> ตารางนี้อิงข้อมูลจากชุมชน (README ของ `ar37-rs/winlator_mali`) ยังไม่ได้ทดสอบบนเครื่องจริง
> ถ้าเกมบนเครื่องคุณไม่ขึ้นภาพ ลองสลับ DXVK/WineD3D ในหน้าตั้งค่า แล้วแจ้งผลกลับมาเพื่อปรับตาราง

## ดาวน์โหลด APK
แท็บ **Actions** → เลือก run ล่าสุด → ด้านล่างสุดหัวข้อ **Artifacts** → `litewin-debug-apk`
(ไฟล์ zip ข้างในคือ APK ติดตั้งโดยถอน Winlator ตัวเดิมก่อน เพราะ package เดียวกันแต่ลายเซ็นต่างกัน)

## ถัดไป
- `shell/`: Compose Shell ต้องเพิ่ม Kotlin + Compose ใน `app/build.gradle` และต่อเข้า `XServerDisplayActivity` (ดู `shell/build.gradle.notes`)
- ใน Winlator 11.3 เดสก์ท็อปคือ explorer ของ Wine ที่วาดบน X server การแทนที่ด้วย Compose เป็นงานก้อนใหญ่ ควรทำหลัง build + ทดสอบ GPU profile บนเครื่องจริงผ่านแล้ว
