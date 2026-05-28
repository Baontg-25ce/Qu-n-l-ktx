package org.example.dao;

import org.example.entity.Room;
import org.example.entity.Student;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class StudentDAO {

    // =====================================================
    // SAVE
    // =====================================================
    public boolean save(Student student) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction =
                    session.beginTransaction();

            session.persist(student);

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

    // =====================================================
    // UPDATE
    // =====================================================
    public boolean update(Student student) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction =
                    session.beginTransaction();

            session.merge(student);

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

    // =====================================================
    // DELETE
    // =====================================================
    public boolean delete(Student student) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction =
                    session.beginTransaction();

            Student managedStudent =
                    session.get(
                            Student.class,
                            student.getId()
                    );

            if (managedStudent == null) {

                return false;
            }

            // =========================================
            // UPDATE ROOM
            // =========================================
            if (managedStudent.getRoom() != null) {

                Room room =
                        managedStudent.getRoom();

                int current =
                        room.getCurrentOccupancy();

                if (current > 0) {

                    room.setCurrentOccupancy(
                            current - 1
                    );
                }

                room.updateStatus();

                session.merge(room);
            }

            session.remove(managedStudent);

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

    // =====================================================
    // FIND BY ID
    // =====================================================
    public Student findById(Integer id) {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            return session.get(
                    Student.class,
                    id
            );

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =====================================================
    // FIND BY STUDENT CODE
    // =====================================================
    public Student findByStudentCode(
            String studentCode
    ) {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            String hql =
                    "FROM Student " +
                            "WHERE studentCode = :studentCode";

            Query<Student> query =
                    session.createQuery(
                            hql,
                            Student.class
                    );

            query.setParameter(
                    "studentCode",
                    studentCode
            );

            return query.uniqueResult();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =====================================================
    // FIND ALL
    // =====================================================
    public List<Student> findAll() {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            return session.createQuery(
                    "FROM Student ORDER BY id DESC",
                    Student.class
            ).list();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =====================================================
    // FIND BY ROOM
    // =====================================================
    public List<Student> findByRoomId(
            Integer roomId
    ) {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            String hql =
                    "FROM Student " +
                            "WHERE room.id = :roomId";

            Query<Student> query =
                    session.createQuery(
                            hql,
                            Student.class
                    );

            query.setParameter(
                    "roomId",
                    roomId
            );

            return query.list();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =====================================================
    // FIND BY USER ID
    // =====================================================
    public Student findByUserId(
            Integer userId
    ) {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            String hql =
                    "FROM Student " +
                            "WHERE user.id = :userId";

            Query<Student> query =
                    session.createQuery(
                            hql,
                            Student.class
                    );

            query.setParameter(
                    "userId",
                    userId
            );

            return query.uniqueResult();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =====================================================
    // STUDENT REQUEST ROOM
    // =====================================================
    public boolean requestRoom(
            int studentId,
            int roomId
    ) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction =
                    session.beginTransaction();

            Student student =
                    session.get(
                            Student.class,
                            studentId
                    );

            Room room =
                    session.get(
                            Room.class,
                            roomId
                    );

            if (student == null
                    || room == null) {

                return false;
            }

            // =========================================
            // ĐÃ CÓ PHÒNG
            // =========================================
            if (student.getRoom() != null) {

                return false;
            }

            // =========================================
            // ĐANG CHỜ DUYỆT
            // =========================================
            if ("PENDING".equalsIgnoreCase(
                    student.getRoomRequestStatus()
            )) {

                return false;
            }

            // =========================================
            // PHÒNG ĐẦY
            // =========================================
            if ("FULL".equalsIgnoreCase(
                    room.getStatus()
            )) {

                return false;
            }

            student.setRequestRoom(room);

            student.setRoomRequestStatus(
                    "PENDING"
            );

            session.merge(student);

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

    // =====================================================
    // GET PENDING REQUESTS
    // =====================================================
    public List<Student> getPendingRequests() {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            String hql =
                    "FROM Student " +
                            "WHERE roomRequestStatus = 'PENDING'";

            return session.createQuery(
                    hql,
                    Student.class
            ).list();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =====================================================
    // APPROVE ROOM REQUEST
    // =====================================================
    public boolean approveRoomRequest(
            int studentId
    ) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction =
                    session.beginTransaction();

            Student student =
                    session.get(
                            Student.class,
                            studentId
                    );

            if (student == null) {

                return false;
            }

            Room room =
                    student.getRequestRoom();

            if (room == null) {

                return false;
            }

            // =========================================
            // ROOM FULL
            // =========================================
            if (room.getCurrentOccupancy()
                    >= room.getCapacity()) {

                room.setStatus("FULL");

                session.merge(room);

                return false;
            }

            // =========================================
            // APPROVE
            // =========================================
            student.setRoom(room);

            student.setRequestRoom(null);

            student.setRoomRequestStatus(
                    "APPROVED"
            );

            // =========================================
            // UPDATE ROOM
            // =========================================
            room.setCurrentOccupancy(
                    room.getCurrentOccupancy() + 1
            );

            room.updateStatus();

            session.merge(room);

            session.merge(student);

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

    // =====================================================
    // REJECT ROOM REQUEST
    // =====================================================
    public boolean rejectRoomRequest(
            int studentId
    ) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction =
                    session.beginTransaction();

            Student student =
                    session.get(
                            Student.class,
                            studentId
                    );

            if (student == null) {

                return false;
            }

            student.setRequestRoom(null);

            student.setRoomRequestStatus(
                    "REJECTED"
            );

            session.merge(student);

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
}