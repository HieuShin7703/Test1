package uth.edu.service;

import uth.edu.dao.AdminDAO;
import uth.edu.dao.SCTechnicianDAO;
import uth.edu.pojo.Admin;
import uth.edu.pojo.EVMStaff;
import uth.edu.pojo.SCStaff;
import uth.edu.pojo.SCTechnician;
import uth.edu.pojo.User;
import uth.edu.repositories.UserRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * UserService - Service layer cho quản lý người dùng
 * Cung cấp các chức năng: Login, GetUsers, GetUserProfile, ManageUserAccount, GetTechnicians
 */
public class UserService {

    private UserRepository userRepository;
    private AdminDAO adminDAO;
    private SCTechnicianDAO technicianDAO;

    public UserService() {
        userRepository = new UserRepository();
        adminDAO = new AdminDAO("Hibernate.cfg.xml");
        technicianDAO = new SCTechnicianDAO("Hibernate.cfg.xml");
    }

    /**
     * a) Login - Xác thực đăng nhập người dùng
     * @param userName Tên đăng nhập
     * @param password Mật khẩu
     * @return User object nếu đăng nhập thành công, null nếu thất bại
     */
    public User Login(String userName, String password) {
        try {
            // Tìm user theo userName
            User user = userRepository.getUserByUserName(userName);
            
            // Kiểm tra user có tồn tại và password có khớp không
            if (user != null && user.getPassword().equals(password)) {
                return user;
            }
            
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * b) GetUsers - Lấy danh sách người dùng với phân trang
     * @return Danh sách users với phân trang (20 records mỗi trang, mặc định trang 1)
     */
    public List<User> GetUsers() {
        try {
            // Lấy trang đầu tiên với 20 records
            return userRepository.getAllUsers(1, 20);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * b) GetUsers - Lấy danh sách người dùng với phân trang (overload method)
     * @param page Số trang cần lấy
     * @return Danh sách users với phân trang (20 records mỗi trang)
     */
    public List<User> GetUsers(int page) {
        try {
            return userRepository.getAllUsers(page, 20);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * c) GetUserProfile - Lấy thông tin profile của user theo ID
     * @param userId ID của user cần lấy thông tin
     * @return User object chứa thông tin profile, null nếu không tìm thấy
     */
    public User GetUserProfile(Integer userId) {
        try {
            return userRepository.getUserById(userId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * d) ManageUserAccount - Quản lý tài khoản người dùng (chức năng của Admin)
     * Cho phép Admin tạo mới hoặc cập nhật user với role tương ứng
     * - Nếu userData.getUserID() == null: Tạo user mới với role được chỉ định
     * - Nếu userData.getUserID() != null: Cập nhật user hiện có
     * @param adminId ID của Admin đang thực hiện thao tác
     * @param userData Dữ liệu user cần quản lý
     * @param role Role của user: "ADMIN", "SC_STAFF", "SC_TECHNICIAN", "EVM_STAFF"
     * @return true nếu thao tác thành công, false nếu thất bại
     */
    public boolean ManageUserAccount(Integer adminId, User userData, String role) {
        try {
            // Kiểm tra quyền Admin
            Admin admin = adminDAO.getAdminById(adminId);
            if (admin == null) {
                System.out.println("Admin không tồn tại hoặc không có quyền thực hiện thao tác này.");
                return false;
            }

            // Kiểm tra userData hợp lệ
            if (userData == null) {
                System.out.println("Dữ liệu user không hợp lệ.");
                return false;
            }

            // Nếu userID == null: Tạo mới user
            if (userData.getUserID() <= 0) {
                return createUserWithRole(userData, role);
            }
            // Nếu userID != null: Cập nhật user hiện có
            else {
                return updateUserWithRole(userData, role);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Helper method để tạo user mới với role tương ứng
     */
    private boolean createUserWithRole(User userData, String role) {
        try {
            User newUser = null;
            
            switch (role.toUpperCase()) {
                case "ADMIN":
                    newUser = new Admin(userData.getUserName(), userData.getPassword(), userData.getName());
                    break;
                
                case "SC_STAFF":
                    newUser = new SCStaff(userData.getUserName(), userData.getPassword(), 
                                         null, userData.getName(), userData.getEmail());
                    break;
                
                case "SC_TECHNICIAN":
                    newUser = new SCTechnician(userData.getUserName(), userData.getPassword(), userData.getName());
                    break;
                
                case "EVM_STAFF":
                    newUser = new EVMStaff(userData.getUserName(), userData.getPassword(), userData.getName());
                    break;
                
                default:
                    System.out.println("Role không hợp lệ: " + role);
                    return false;
            }
            
            if (newUser != null) {
                newUser.setEmail(userData.getEmail());
                newUser.setPhone(userData.getPhone());
                userRepository.addUser(newUser);
                return true;
            }
            
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Helper method để cập nhật user với role tương ứng
     */
    private boolean updateUserWithRole(User userData, String role) {
        try {
            if (userData == null || userData.getUserID() == 0) {
                return false;
            }
            
            User existingUser = userRepository.getUserById(userData.getUserID());
            if (existingUser == null) {
                return false;
            }
            
            // Cập nhật thông tin cơ bản
            existingUser.setUserName(userData.getUserName());
            existingUser.setPassword(userData.getPassword());
            existingUser.setName(userData.getName());
            existingUser.setEmail(userData.getEmail());
            existingUser.setPhone(userData.getPhone());
            
            userRepository.updateUser(existingUser);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * e) GetTechnicians - Lấy danh sách technicians (chức năng của SCStaff)
     * @param scStaffID ID của SCStaff đang yêu cầu danh sách technicians
     * @return Danh sách tất cả SCTechnician trong hệ thống
     */
    public List<SCTechnician> GetTechnicians(Integer scStaffID) {
        try {
            // Kiểm tra SCStaff có tồn tại không
            User staff = userRepository.getUserById(scStaffID);
            if (staff == null || !(staff instanceof SCStaff)) {
                System.out.println("SCStaff không tồn tại hoặc ID không hợp lệ.");
                return new ArrayList<>();
            }
            
            // Lấy danh sách tất cả technicians
            return technicianDAO.getAllTechnicians();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
  bỏ hết comment đi