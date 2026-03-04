TasksManager App

This is a simple android application for managing to-do lists. It is used as an example. 

Design Choices
   1. RecyclerView with Adapter: It is used to display the user's tasks. It is efficient in handling large data sets. It also allows view recycling, which means the views are recycled and reused. 
   2. SharedPreferences: It is used for data storage. It stores the data in JSON format. It stores data under a single key, "Tasks". 
   3. Modular Model: It is used to store task data. It stores task data such as id, text, status, and time.

Secure Coding Practices
   1. Input Validation: The user input for task text is validated and checked for blank values before adding it to the list. This reduces potential misuse of the input field.
   2. Data Storage Considerations: Though SharedPreferences is used here for simplicity, it is not advisable to store sensitive information in plain JSON format here. In a real-world application, tasks could be encrypted and stored securely. Also, key and preference names are constant variables, reducing the chance of typo errors and potential injections.
   3. Minimal Permissions: The application does not request any dangerous permissions because it is local and follows the principle of least privilege.
      
<img width="1670" height="1048" alt="Screenshot - Add New Task" src="https://github.com/user-attachments/assets/d730fbf0-ba81-4de1-9f5a-fc49c4fbba93" />
<img width="1678" height="1049" alt="Screenshot - Tasks List" src="https://github.com/user-attachments/assets/db700d18-ace5-479a-bd31-ef6a9f746e3d" />
<img width="1672" height="1049" alt="Screenshot - Edit Tasks" src="https://github.com/user-attachments/assets/5dc85058-4184-450b-9d7a-bca1c28c3c26" />
