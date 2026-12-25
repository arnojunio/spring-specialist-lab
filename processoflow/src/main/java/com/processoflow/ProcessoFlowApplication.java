package com.processoflow;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.processoflow.aop.AuditoriaStore;
import com.processoflow.config.AppConfig;
import com.processoflow.domain.Protocolo;
import com.processoflow.service.ProcessoService;

public class ProcessoFlowApplication {
    public static void main(String[] args) {
        try (var ctx = new AnnotationConfigApplicationContext(AppConfig.class)) {
            var processoService = ctx.getBean(ProcessoService.class);
            var auditoria = ctx.getBean(AuditoriaStore.class);
            // abrindo processo
            processoService.abrir("123", "Assunto");

            // encaminhando processo
            processoService.encaminhar("123", "DTI", "Arno Junio", "FYD");

            // concluindo processo
            processoService.deferir("123", "Deferido");

            // buscar protocolo
            var processo = processoService.buscarPorProtocolo(new Protocolo("123"));
            System.out.println("Resumo do processo: " + processo.orElseThrow().resumoStatus());

            auditoria.listarTodos().forEach(System.out::println);
        }
    }
}