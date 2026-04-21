package br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.exceptions;

public class SenhaIncorretaException extends RuntimeException {
    public SenhaIncorretaException(String message) {
        super(message);
    }
}