package org.example.util;

import org.example.entity.ChatMessage;
import org.example.entity.Contract;
import org.example.entity.Invoice;
import org.example.entity.Room;
import org.example.entity.Student;
import org.example.entity.User;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static final SessionFactory sessionFactory;

    static {
        try {
            Configuration configuration =
                    new Configuration();

            configuration.configure("hibernate.cfg.xml");

            configuration.addAnnotatedClass(User.class);
            configuration.addAnnotatedClass(Student.class);
            configuration.addAnnotatedClass(Room.class);
            configuration.addAnnotatedClass(Contract.class);
            configuration.addAnnotatedClass(Invoice.class);
            configuration.addAnnotatedClass(ChatMessage.class);

            sessionFactory =
                    configuration.buildSessionFactory();

            System.out.println("Hibernate connected successfully!");

        } catch (Throwable e) {

            System.out.println("Hibernate connection failed!");

            e.printStackTrace();

            throw new ExceptionInInitializerError(e);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {

        if (sessionFactory != null) {
            sessionFactory.close();
            System.out.println("Hibernate closed!");
        }
    }
}