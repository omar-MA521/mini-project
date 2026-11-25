Michaels user stories:

- As a student who is searching for internships/opportunities, I'd like student opportunities to be visible in the application so I can stay up to date on available jobs in my area and apply quickly.
 occasional- As a student who arrives very late/misses lectures, I'd like to be able to set a reminder on my phone for lectures through the application so that I could arrive to lectures on time.


- As a student who regularly runs out of mobile data, I'd want to be able to view my timetable without wifi so I can always see when my lectures are.
Acceptance criteria:
* Given Michael has no internet connection, when he opens his timetable, then the application shows the latest saved timetable along with the message “Offline viewing - last saved at [time]”
* Given Michael has an internet connection, when he opens his timetable, then the application would fetch the data from the UoL server along with a small note at the top “Connected - synced”



- As a student who occasionally enters the wrong room, I want to be notified when I check in to the wrong room so that I can realise my mistake early and still get to the correct room on time. 
Acceptance criteria:
* Given Michael enters the right room, when he checks in, then the app does not alert and the check in proceeds as usual. 
* Given Michael has no lectures for x day, when he checks in, then the app reminds him “friendly reminder: you have no lecture scheduled at this time”
* Given Michael enters the wrong room, when he checks in, then app alerts him with a message "It seems you may be in the wrong room, you have a lecture in room XYZ, you're currently in room ABC" 
