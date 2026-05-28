package org.example.dao;

import org.example.entity.ChatMessage;
import org.example.entity.User;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class ChatMessageDAO {

    public boolean sendMessage(
            User sender,
            User receiver,
            String message
    ) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction = session.beginTransaction();

            User managedSender =
                    session.get(User.class, sender.getId());

            User managedReceiver =
                    session.get(User.class, receiver.getId());

            ChatMessage chatMessage =
                    new ChatMessage(
                            managedSender,
                            managedReceiver,
                            message
                    );

            session.persist(chatMessage);

            transaction.commit();

            return true;

        } catch (Exception e) {

            if (transaction != null) {
                transaction.rollback();
            }

            e.printStackTrace();

            return false;
        }
    }

    public List<ChatMessage> getConversation(
            Integer user1Id,
            Integer user2Id
    ) {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            String hql =
                    "FROM ChatMessage c " +
                            "WHERE " +
                            "(c.sender.id = :user1Id AND c.receiver.id = :user2Id) " +
                            "OR " +
                            "(c.sender.id = :user2Id AND c.receiver.id = :user1Id) " +
                            "ORDER BY c.sentAt ASC";

            return session.createQuery(
                            hql,
                            ChatMessage.class
                    )
                    .setParameter("user1Id", user1Id)
                    .setParameter("user2Id", user2Id)
                    .list();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }
}