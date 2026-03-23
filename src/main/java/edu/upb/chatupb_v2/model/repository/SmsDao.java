package edu.upb.chatupb_v2.model.repository;

import lombok.extern.slf4j.Slf4j;

import java.net.ConnectException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Slf4j
public class SmsDao {

    private DaoHelper<Sms> helper;

    public SmsDao(){
        helper = new DaoHelper<>();
    }

    DaoHelper.ResultReader<Sms> resultReader = result -> {
        Sms prefacturaSync = new Sms();
        if (existColumn(result, Sms.Column.ID)) {
            prefacturaSync.setId(result.getLong(Sms.Column.ID));
        }
        if (existColumn(result, Sms.Column.CHATID)) {
            prefacturaSync.setCHATID(result.getString(Sms.Column.CHATID));
        }
        if (existColumn(result, Sms.Column.SENDERID)) {
            prefacturaSync.setSENDERID(result.getString(Sms.Column.SENDERID));
        }
        return prefacturaSync;
    };

    public static boolean existColumn(ResultSet result, String columnName) {
        try {
            result.findColumn(columnName);
            return true;
        } catch (SQLException sqlex) {
            //log.error("No se encontro la columna: {}", columnName); // log innecesario
        }
        return false;
    }

    //BORRAR EL FINDALL
    public List<Sms> findAll() throws ConnectException, SQLException {
        String query = "SELECT * FROM sms";
        return helper.executeQuery(query, resultReader);
    }

    public boolean exist(String argument) throws ConnectException, SQLException {
        String query = "SELECT count(*) FROM sms WHERE " + argument;
        return helper.executeQueryCount(query, null) == 1;
    }

    public boolean existByCode(String code) throws ConnectException, SQLException {
        String query = "SELECT count(*) FROM sms WHERE code='" + code + "'";
        return helper.executeQueryCount(query, null) == 1;
    }

    public Sms findByCode(String code) throws ConnectException, SQLException {
        String query = "SELECT * FROM sms WHERE code ='" + code + "'";
        System.out.println(query);
        List<Sms> list = helper.executeQuery(query, resultReader);
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    public void update(String query) throws Exception {
        helper.update(query, null);
    }

    public void save(Sms sms) throws Exception {
        String query = "INSERT INTO sms(chat_id, sender_id) values (?,?)";
        DaoHelper.QueryParameters params = new DaoHelper.QueryParameters() {
            @Override
            public void setParameters(PreparedStatement pst) throws SQLException {
                pst.setString(1, sms.getCHATID());
                pst.setString(2, sms.getSENDERID());
            }
        };
        helper.insert(query, params, sms);
    }

    public void update(Sms sms) throws Exception { //este cambia en la DB el id del chat con alguien (si cambia la ip de alguien)[implementar?]
        String query = "UPDATE sms SET chat_id=? WHERE sender_id =?";
        DaoHelper.QueryParameters params = new DaoHelper.QueryParameters() {
            @Override
            public void setParameters(PreparedStatement pst) throws SQLException {
                pst.setString(1, sms.getCHATID());
                pst.setString(2, sms.getCHATID());
            }
        };
        helper.update(query, params);
    }

    public void update(String query, String conditionWhere) throws SQLException, ConnectException {
        if (query.trim().endsWith("%s")) {
            query = String.format(query, conditionWhere);
        } else {
            query = String.format("%s %s", query, conditionWhere);
        }
        helper.update(query, null);
    }

    public void insertSms(long chatId, long senderIntId, String content) throws Exception {
        String query = "INSERT INTO sms (chat_id, sender_id, content) VALUES (?,?,?)";
        java.sql.Connection conn = ConnectionDB.getInstance().getConection();
        java.sql.PreparedStatement st = conn.prepareStatement(query);
        st.setLong(1, chatId);
        st.setLong(2, senderIntId);
        st.setString(3, content);
        st.executeUpdate();
    }

    public void deleteSmsByContent(long chatId, long senderIntId, String content) throws Exception {
        String query2;
        if (content.equals("[IMAGEN]")) {
            query2 = "DELETE FROM sms WHERE id = (SELECT id FROM sms WHERE chat_id = ? AND sender_id = ? AND content LIKE '[IMAGEN] %' ORDER BY id DESC LIMIT 1)";
        } else {
            query2 = "DELETE FROM sms WHERE id = (SELECT id FROM sms WHERE chat_id = ? AND sender_id = ? AND content = ? ORDER BY id DESC LIMIT 1)";
        }
        java.sql.Connection conn = ConnectionDB.getInstance().getConection();
        java.sql.PreparedStatement st = conn.prepareStatement(query2);
        st.setLong(1, chatId);
        st.setLong(2, senderIntId);
        if (!content.equals("[IMAGEN]")) {
            st.setString(3, content);
        }
        st.executeUpdate();
    }

    public java.sql.ResultSet getHistoryResultSet(long chatId) throws Exception {
        String querySms = "SELECT * FROM sms WHERE chat_id = ? ORDER BY sent_at ASC";
        java.sql.Connection conn = ConnectionDB.getInstance().getConection();
        java.sql.PreparedStatement stSms = conn.prepareStatement(querySms);
        stSms.setLong(1, chatId);
        return stSms.executeQuery();
    }
}
