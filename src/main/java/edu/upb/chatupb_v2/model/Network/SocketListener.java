package edu.upb.chatupb_v2.model.Network;

import edu.upb.chatupb_v2.model.message.Message;

import java.net.ConnectException;
import java.sql.SQLException;



public interface SocketListener {
    void onMessage(Message invitacion) throws SQLException, ConnectException;
}

