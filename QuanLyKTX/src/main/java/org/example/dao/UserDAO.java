package org.example.dao;

import org.example.entity.User;
import org.example.util.HibernateUtil;
import org.example.util.PasswordUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class UserDAO {

    // =========================
    // SAVE USER
    // =========================
    public boolean save(User user) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction = session.beginTransaction();

            User existedUser =
                    findByUsername(user.getUsername());

            if (existedUser != null) {
                return false;
            }

            String hashedPassword =
                    PasswordUtil.hashPassword(
                            user.getPassword()
                    );

            user.setPassword(hashedPassword);

            if (user.getRole() == null
                    || user.getRole().trim().isEmpty()) {

                user.setRole("STUDENT");
            }

            if (user.getStatus() == null) {
                user.setStatus(true);
            }

            session.persist(user);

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

    // =========================
    // UPDATE USER
    // =========================
    public boolean update(User user) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction = session.beginTransaction();

            session.merge(user);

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

    // =========================
    // DELETE USER
    // =========================
    public boolean delete(User user) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction = session.beginTransaction();

            User managedUser =
                    session.get(
                            User.class,
                            user.getId()
                    );

            if (managedUser == null) {
                return false;
            }

            session.remove(managedUser);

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

    // =========================
    // FIND BY ID
    // =========================
    public User findById(Integer id) {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            return session.get(User.class, id);

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =========================
    // FIND BY USERNAME
    // =========================
    public User findByUsername(String username) {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            if (username == null) {
                return null;
            }

            String hql =
                    "FROM User WHERE username = :username";

            Query<User> query =
                    session.createQuery(
                            hql,
                            User.class
                    );

            query.setParameter(
                    "username",
                    username.trim()
            );

            return query.uniqueResult();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =========================
    // LOGIN
    // =========================
    public User login(
            String username,
            String password
    ) {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            if (username == null || password == null) {
                return null;
            }

            String hql =
                    "FROM User WHERE username = :username";

            Query<User> query =
                    session.createQuery(
                            hql,
                            User.class
                    );

            query.setParameter(
                    "username",
                    username.trim()
            );

            User user =
                    query.uniqueResult();

            if (user == null) {
                return null;
            }

            if (user.getStatus() == null
                    || !user.getStatus()) {
                return null;
            }

            boolean validPassword =
                    PasswordUtil.verifyPassword(
                            password,
                            user.getPassword()
                    );

            if (!validPassword) {
                return null;
            }

            return user;

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =========================
    // FIND ALL
    // =========================
    public List<User> findAll() {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            return session.createQuery(
                    "FROM User ORDER BY id DESC",
                    User.class
            ).list();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }
}