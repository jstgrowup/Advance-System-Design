import java.util.List;

public class UserRepositoryImpl implements UserRepository{
    private InMemoryDatabase db;

    public UserRepositoryImpl() {
        this.db = new InMemoryDatabase();
        this.db.seeder(); // fill the 2000 dummy users, otherwise the list is empty
    }

    public UserRepositoryImpl(InMemoryDatabase db){
        this.db=db;

    }
    @Override 
    public List<String> findUsers(int limit, int offset) {
        List<String> allUsers = db.getUsers();
        int start = (offset - 1) * limit;
        int end = Math.min(start + limit, allUsers.size());
        if (start >= allUsers.size()) {
            return List.of();
        }
        return allUsers.subList(start, end);
    }
}
