package org.opencarproject.launcher.core.pure

import org.opencarproject.launcher.core.model.WeatherPosition

/** Places the weather and the standalone speedometer in the top bar so they never share a spot. */
object TopBarSides {

    /**
     * Where the speedometer goes: its [chosen] spot or, without one (or when the weather already
     * took it), the side opposite the [weather] (the right one if the weather is centered).
     */
    fun speedometer(chosen: WeatherPosition?, weather: WeatherPosition): WeatherPosition =
        chosen?.takeIf { it != weather }
            ?: if (weather == WeatherPosition.RIGHT) WeatherPosition.LEFT else WeatherPosition.RIGHT

    /** New weather spot after moving the speedometer to [target]: they swap if it was the weather's. */
    fun weatherAfterMovingSpeedometer(target: WeatherPosition, chosen: WeatherPosition?, weather: WeatherPosition): WeatherPosition =
        if (target == weather) speedometer(chosen, weather) else weather

    /** New speedometer choice after moving the weather to [target]: they swap if it was the speedometer's. */
    fun speedometerAfterMovingWeather(target: WeatherPosition, chosen: WeatherPosition?, weather: WeatherPosition): WeatherPosition? =
        if (chosen != null && target != weather && target == speedometer(chosen, weather)) weather else chosen
}
