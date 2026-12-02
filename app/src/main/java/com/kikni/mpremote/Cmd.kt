package com.kikni.mpremote

enum class Cmd(val label: String, val short: String, val icon: Int) {
    VEHICLE_START("시동시작", "시동", R.drawable.ic_power),
    VEHICLE_STOP("시동종료", "시동끄기", R.drawable.ic_power_off),
    DOOR_LOCK("도어잠금", "잠금", R.drawable.ic_lock),
    DOOR_UNLOCK("도어잠금해제", "해제", R.drawable.ic_unlock),
    WINDOW_CLOSE("창문닫기", "창문닫기", R.drawable.ic_up),
    WINDOW_OPEN("창문열기", "창문열기", R.drawable.ic_down),
    TRUNK_OPEN("트렁크열기", "트렁크", R.drawable.ic_car),
    TRUNK_CLOSE("트렁크닫기", "트렁크닫기", R.drawable.ic_car),
    PANIC("패닉(경적)", "경적", R.drawable.ic_horn),
    SUNROOF_CLOSE("선루프닫기", "선루프닫기", R.drawable.ic_sun),
    SUNROOF_OPEN("선루프열기", "선루프열기", R.drawable.ic_sun),
    SUNROOF_TILT("선루프틸트", "틸트", R.drawable.ic_tilt);

    companion object {
        fun of(s: String?): Cmd? = values().firstOrNull { it.name == s }
        val WIDGET = listOf(VEHICLE_START, VEHICLE_STOP, DOOR_LOCK, DOOR_UNLOCK, TRUNK_OPEN, WINDOW_CLOSE, WINDOW_OPEN, PANIC)
    }
}
