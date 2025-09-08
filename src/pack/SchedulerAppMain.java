package pack;

import java.util.Date;

public class SchedulerAppMain {
    public static void main(String[] args) {
        SchedulerService service = new SchedulerService();

        // Add users
        User u1 = new User(1, "Vanitha", "vanitha@mail.com", "Admin");
        service.addUser(u1);

        // Add channels
        Channel twitter = new TwitterChannel(101);
        Channel linkedin = new LinkedInChannel(102);
        service.addChannel(twitter);
        service.addChannel(linkedin);

        // ✅ Now User creates posts (instead of service directly)
        Post p1 = u1.createPost(service, "Hello Twitter World!", new Date(), twitter);
        Post p2 = u1.createPost(service, "Professional post for LinkedIn!", new Date(), linkedin);
        Post p3 = u1.createPost(service, "This is a very long post that will exceed Twitter's limit ........"
                + "..................................................................", new Date(), twitter);

        // Schedule posts
        service.schedulePost(p1);
        service.schedulePost(p2, new Date());

        // Publish posts
        service.publishPost(p1);
        service.publishPost(p2);
        service.publishPost(p3);

        // Reports
        service.listPostsByChannel("Twitter");
        service.listPostsByChannel("LinkedIn");

        // Show channel stats
        twitter.displayStats();
        linkedin.displayStats();
    }
}

