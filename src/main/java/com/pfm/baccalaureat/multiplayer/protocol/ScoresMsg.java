package com.pfm.baccalaureat.multiplayer.protocol;

import java.util.Map;

public class ScoresMsg extends Msg {
    public Map<String, Integer> totalScoreByPlayer; // nickname -> score
    public ScoresMsg() { super("SCORES"); }
}
