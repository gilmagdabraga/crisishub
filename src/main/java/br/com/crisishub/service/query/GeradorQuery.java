package br.com.crisishub.service.query;

import br.com.crisishub.model.Incidente;

public interface GeradorQuery {

    String gerar(Incidente incidente);
}