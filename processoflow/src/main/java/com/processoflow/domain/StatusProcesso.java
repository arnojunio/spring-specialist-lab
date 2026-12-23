package com.processoflow.domain;

public sealed interface StatusProcesso permits Aberto, EmAnalise, Deferido, Indeferido {

}
