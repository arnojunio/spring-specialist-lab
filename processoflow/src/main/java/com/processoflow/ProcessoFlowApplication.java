package com.processoflow;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.processoflow.config.AppConfig;
import com.processoflow.domain.Protocolo;
import com.processoflow.service.ProcessoService;

public class ProcessoFlowApplication {
    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(AppConfig.class)) {
            var processoService = ctx.getBean(ProcessoService.class);
            // abrindo processo
            processoService.abrir("123", "Assunto");
            System.out.println("Processo criado com sucesso!");

            // encaminando processo
            processoService.encaminhar("123", "DTI", "Arno Junio", "FYD");
            System.out.println("Processo encaminhado com sucesso!");

            // concluindo processo
            processoService.deferir("123", "Deferido");
            System.out.println("Processo concluído com sucesso!");

            // buscar protocolo
            var processo = processoService.buscarPorProtocolo(new Protocolo("123"));
            System.out.println("Resumo do processo: " + processo.orElseThrow().resumoStatus());
        }
    }
}