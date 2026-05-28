package org.example.dao;

import org.example.entity.Room;
import org.example.entity.Student;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class RoomDAO {

    // =====================================================
    // SAVE ROOM
    // =====================================================
    public boolean save(Room room) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction =
                    session.beginTransaction();

            if (room.getCurrentOccupancy() == null) {

                room.setCurrentOccupancy(0);
            }

            updateRoomStatus(room);

            session.persist(room);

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
    // UPDATE ROOM
    // =====================================================
    public boolean update(Room room) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction =
                    session.beginTransaction();

            updateRoomStatus(room);

            session.merge(room);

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
    // DELETE ROOM
    // =====================================================
    public boolean delete(Room room) {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction =
                    session.beginTransaction();

            Room managedRoom =
                    session.get(
                            Room.class,
                            room.getId()
                    );

            if (managedRoom == null) {

                return false;
            }

            // =========================================
            // REMOVE ROOM FROM STUDENTS
            // =========================================
            String hql =
                    "FROM Student WHERE room.id = :roomId";

            List<Student> students =
                    session.createQuery(
                                    hql,
                                    Student.class
                            )
                            .setParameter(
                                    "roomId",
                                    managedRoom.getId()
                            )
                            .list();

            for (Student student : students) {

                student.setRoom(null);

                session.merge(student);
            }

            session.remove(managedRoom);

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
    public Room findById(Integer id) {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            return session.get(
                    Room.class,
                    id
            );

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =====================================================
    // FIND ROOM WITH STUDENTS
    // =====================================================
    public Room findByIdWithStudents(Integer id) {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            String hql =
                    "SELECT DISTINCT r " +
                            "FROM Room r " +
                            "LEFT JOIN FETCH r.students " +
                            "WHERE r.id = :id";

            Query<Room> query =
                    session.createQuery(
                            hql,
                            Room.class
                    );

            query.setParameter(
                    "id",
                    id
            );

            return query.uniqueResult();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =====================================================
    // FIND BY ROOM NUMBER
    // =====================================================
    public Room findByRoomNumber(String roomNumber) {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            String hql =
                    "FROM Room " +
                            "WHERE roomNumber = :roomNumber";

            Query<Room> query =
                    session.createQuery(
                            hql,
                            Room.class
                    );

            query.setParameter(
                    "roomNumber",
                    roomNumber.trim()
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
    public List<Room> findAll() {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            return session.createQuery(
                    "FROM Room ORDER BY roomNumber",
                    Room.class
            ).list();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =====================================================
    // FIND AVAILABLE ROOMS
    // =====================================================
    public List<Room> findAvailableRooms() {

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            String hql =
                    "FROM Room " +
                            "WHERE status = 'AVAILABLE'";

            return session.createQuery(
                    hql,
                    Room.class
            ).list();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    // =====================================================
    // ADD STUDENT TO ROOM
    // =====================================================
    public boolean addStudentToRoom(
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

            if (student == null) {

                return false;
            }

            Room room =
                    session.get(
                            Room.class,
                            roomId
                    );

            if (room == null) {

                return false;
            }

            // =========================================
            // STUDENT ALREADY HAS ROOM
            // =========================================
            if (student.getRoom() != null) {

                return false;
            }

            // =========================================
            // CHECK ROOM FULL
            // =========================================
            refreshSingleRoom(session, room);

            if (room.getCurrentOccupancy()
                    >= room.getCapacity()) {

                return false;
            }

            // =========================================
            // ADD STUDENT
            // =========================================
            student.setRoom(room);

            session.merge(student);

            // =========================================
            // UPDATE ROOM
            // =========================================
            room.setCurrentOccupancy(
                    room.getCurrentOccupancy() + 1
            );

            updateRoomStatus(room);

            session.merge(room);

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
    // REMOVE STUDENT FROM ROOM
    // =====================================================
    public boolean removeStudentFromRoom(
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

            if (student == null
                    || student.getRoom() == null) {

                return false;
            }

            Room room =
                    student.getRoom();

            // =========================================
            // REMOVE ROOM
            // =========================================
            student.setRoom(null);

            session.merge(student);

            // =========================================
            // UPDATE ROOM
            // =========================================
            refreshSingleRoom(session, room);

            session.merge(room);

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
    // GET STUDENTS IN ROOM
    // =====================================================
    public List<Student> getStudentsInRoom(
            int roomId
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
    // REFRESH ALL ROOM STATUS
    // =====================================================
    public void refreshRoomStatus() {

        Transaction transaction = null;

        try (
                Session session =
                        HibernateUtil
                                .getSessionFactory()
                                .openSession()
        ) {

            transaction =
                    session.beginTransaction();

            List<Room> rooms =
                    session.createQuery(
                            "FROM Room",
                            Room.class
                    ).list();

            for (Room room : rooms) {

                refreshSingleRoom(session, room);

                session.merge(room);
            }

            transaction.commit();

        } catch (Exception e) {

            if (transaction != null) {

                transaction.rollback();
            }

            e.printStackTrace();
        }
    }

    // =====================================================
    // REFRESH SINGLE ROOM
    // =====================================================
    private void refreshSingleRoom(
            Session session,
            Room room
    ) {

        String hql =
                "SELECT COUNT(s) " +
                        "FROM Student s " +
                        "WHERE s.room.id = :roomId";

        Long count =
                session.createQuery(
                                hql,
                                Long.class
                        )
                        .setParameter(
                                "roomId",
                                room.getId()
                        )
                        .uniqueResult();

        int current =
                count != null
                        ? count.intValue()
                        : 0;

        room.setCurrentOccupancy(current);

        updateRoomStatus(room);
    }

    // =====================================================
    // UPDATE STATUS
    // =====================================================
    private void updateRoomStatus(Room room) {

        if (room.getCurrentOccupancy()
                >= room.getCapacity()) {

            room.setStatus("FULL");

        } else {

            room.setStatus("AVAILABLE");
        }
    }
}