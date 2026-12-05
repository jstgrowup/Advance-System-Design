public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = new UserRepositoryImpl();
    }

    public void getUserOnePlatform() {
        this.userRepository.findUsers(10, 1);
    }
}
