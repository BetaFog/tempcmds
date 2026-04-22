package com.github.betafog.tempcmds;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

public class MiniMessageFormater {

    public Component format(String text){
        return MiniMessage.miniMessage().deserialize(text);
    }
}
