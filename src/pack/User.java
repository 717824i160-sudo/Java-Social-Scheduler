package pack;
import java.util.*;

class User {
    private int id;
    private String name;
    private String email;
    private String role;

    // Constructor
    public User(int id, String name, String email, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    // Getters and Setters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    // Methods
    public void displayUserInfo() {
        System.out.println("User: " + id + ", " + name + ", " + email + ", Role: " + role);
    }

    // ✅ User creates a post (delegates to SchedulerService)
    public Post createPost(SchedulerService service, String content, Date time, Channel channel) {
        System.out.println("👤 " + name + " is creating a post...");
        return service.createPost(content, time, channel);
    }
}
//======================= Post Class =======================
class Post {
 private int postId;
 private String content;
 private Date scheduledTime;
 private Channel channel;
 private String status; // Draft, Scheduled, Published

 // Constructor
 public Post(int postId, String content, Date scheduledTime, Channel channel) {
     this.postId = postId;
     this.content = content;
     this.scheduledTime = scheduledTime;
     this.channel = channel;
     this.status = "Draft";
 }

 // Getters and Setters
 public int getPostId() { return postId; }
 public String getContent() { return content; }
 public Date getScheduledTime() { return scheduledTime; }
 public Channel getChannel() { return channel; }
 public String getStatus() { return status; }
 public void setStatus(String status) { this.status = status; }

 // Methods
 public void displayPost() {
     System.out.println("Post[" + postId + "] on " + channel.getName() +
             " Content: " + content + " | Status: " + status);
 }
}

//======================= Channel Class =======================
abstract class Channel {
 protected int channelId;
 protected String name;
 protected int rateLimit;
 protected boolean active;
 protected int publishedCount = 0;

 public Channel(int channelId, String name, int rateLimit, boolean active) {
     this.channelId = channelId;
     this.name = name;
     this.rateLimit = rateLimit;
     this.active = active;
 }

 public String getName() { return name; }

 // Abstract methods
 public abstract boolean validatePost(Post post);
 public abstract boolean publishPost(Post post);

 // Methods
 public void displayStats() {
     System.out.println(name + " Published Count: " + publishedCount);
 }
}

//======================= TwitterChannel (Inheritance + Overriding) =======================
class TwitterChannel extends Channel {
 public TwitterChannel(int channelId) {
     super(channelId, "Twitter", 5, true);
 }

 @Override
 public boolean validatePost(Post post) {
     return post.getContent().length() <= 280; // Twitter limit
 }

 @Override
 public boolean publishPost(Post post) {
     if (!validatePost(post)) {
         System.out.println("❌ Post exceeds Twitter character limit!");
         return false;
     }
     if (publishedCount >= rateLimit) {
         System.out.println("❌ Twitter rate limit reached!");
         return false;
     }
     publishedCount++;
     post.setStatus("Published");
     System.out.println("✅ Post published on Twitter: " + post.getContent());
     return true;
 }
}

//======================= LinkedInChannel (Inheritance + Overriding) =======================
class LinkedInChannel extends Channel {
 public LinkedInChannel(int channelId) {
     super(channelId, "LinkedIn", 10, true);
 }

 @Override
 public boolean validatePost(Post post) {
     return post.getContent().length() <= 1000; // LinkedIn limit
 }

 @Override
 public boolean publishPost(Post post) {
     if (!validatePost(post)) {
         System.out.println("❌ Post exceeds LinkedIn character limit!");
         return false;
     }
     if (publishedCount >= rateLimit) {
         System.out.println("❌ LinkedIn rate limit reached!");
         return false;
     }
     publishedCount++;
     post.setStatus("Published");
     System.out.println("✅ Post published on LinkedIn: " + post.getContent());
     return true;
 }
}

//======================= SchedulerService Class =======================
class SchedulerService {
 private List<User> users = new ArrayList<>();
 private List<Channel> channels = new ArrayList<>();
 private List<Post> posts = new ArrayList<>();
 private int postCounter = 1;

 // User Management
 public void addUser(User user) {
     users.add(user);
     System.out.println("👤 User added: " + user.getName());
 }

 // Channel Management
 public void addChannel(Channel channel) {
     channels.add(channel);
     System.out.println("📢 Channel added: " + channel.getName());
 }

 // Post Creation
 public Post createPost(String content, Date time, Channel channel) {
     Post post = new Post(postCounter++, content, time, channel);
     posts.add(post);
     System.out.println("📝 Post created: " + content);
     return post;
 }

 // Method Overloading (schedule post now / at time)
 public void schedulePost(Post post) {
     post.setStatus("Scheduled");
     System.out.println("📅 Post scheduled NOW for channel: " + post.getChannel().getName());
 }

 public void schedulePost(Post post, Date time) {
     post.setStatus("Scheduled");
     System.out.println("📅 Post scheduled at " + time + " for channel: " + post.getChannel().getName());
 }

 // Publishing
 public void publishPost(Post post) {
     if (post.getStatus().equals("Scheduled") || post.getStatus().equals("Draft")) {
         boolean success = post.getChannel().publishPost(post);
         if (!success) {
             post.setStatus("Failed");
         }
     } else {
         System.out.println("⚠️ Post already published or failed.");
     }
 }

 // Reporting
 public void listPostsByChannel(String channelName) {
     System.out.println("\n📋 Posts for channel: " + channelName);
     for (Post post : posts) {
         if (post.getChannel().getName().equalsIgnoreCase(channelName)) {
             post.displayPost();
         }
     }
 }
}




