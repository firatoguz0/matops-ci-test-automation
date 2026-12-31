package com.yazilimtasarim.backend.agent;

import com.yazilimtasarim.backend.agent.kontrol.Karar;

/** Denenmiş senaryo ve kodun verdiği karar. İstek hiç yanıt almadıysa donen null olur. */
public record SenaryoSonucu(Senaryo senaryo, Integer donen, Karar karar) {}
