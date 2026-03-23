package edu.upb.chatupb_v2.model.repository;

import java.net.ConnectException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class DecoradorContactDao implements EcontactDao {

    private final EcontactDao daoOriginal;

    public DecoradorContactDao(EcontactDao daoOriginal) {
        this.daoOriginal = daoOriginal;
    }

    @Override
    public List<Contact> findAll() throws ConnectException, SQLException {
        System.out.println("[DECORADOR] Solicitando todos los contactos a la base de datos...");
        return daoOriginal.findAll();
    }

    @Override
    public boolean existColumn(ResultSet result, String columnName) throws ConnectException, SQLException {
        return daoOriginal.existColumn(result, columnName);
    }

    @Override
    public boolean exist(String argument) throws ConnectException, SQLException {
        return daoOriginal.exist(argument);
    }

    @Override
    public boolean existByCode(String code) throws ConnectException, SQLException {
        return daoOriginal.existByCode(code);
    }

    @Override
    public Contact findByCode(String code) throws ConnectException, SQLException {
        System.out.println("[DECORADOR] Buscando contacto con código: " + code);
        return daoOriginal.findByCode(code);
    }

    @Override
    public void update(String query) throws Exception {
        System.out.println("[DECORADOR] Actualizando registro con Query específica.");
        daoOriginal.update(query);
    }

    @Override
    public void save(Contact contact) throws Exception {
        System.out.println("[DECORADOR] Guardando un nuevo contacto: " + contact.getName());
        daoOriginal.save(contact);
    }
}
