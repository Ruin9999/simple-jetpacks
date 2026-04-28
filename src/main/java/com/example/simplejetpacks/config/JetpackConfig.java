package com.example.simplejetpacks.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "simplejetpacks")
public class JetpackConfig implements ConfigData {

    @ConfigEntry.Gui.Tooltip
    public double thrustAccel = 0.10;

    @ConfigEntry.Gui.Tooltip
    public double thrustMaxSpeed = 0.60;

    @ConfigEntry.Gui.Tooltip
    public double hoverAccel = 0.06;

    @ConfigEntry.Gui.Tooltip
    public double hoverMaxFall = -0.15;

    @ConfigEntry.Gui.Tooltip
    public double hoverThreshold = -0.10;
}
