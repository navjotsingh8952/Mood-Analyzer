import logging

import cv2
import requests
from fer import FER


# Function to send aggregated mood data to the server
def send_to_server(mood_data):
    try:
        response = requests.post(server_url, json=mood_data)
        if response.status_code == 200:
            logging.info("Mood data sent successfully")
        else:
            logging.warning(f"Failed to send data: {response.status_code}")
    except Exception as e:
        logging.error(f"Error sending data: {e}")
        print(f"Error sending data: {e}")


# Capture images, detect mood, and aggregate mood data
def capture_and_detect_mood():
    mood_count = {
        "angry": 0,
        "disgust": 0,
        "fear": 0,
        "happy": 0,
        "sad": 0,
        "surprise": 0,
        "neutral": 0
    }
    capture_count = 0

    while capture_count < 80:  # 80 captures in 1 minute
        ret, frame = camera.read()

        if not ret:
            logging.error("Failed to capture frame")
            print("Failed to capture frame")
            break

        # Detect emotions in the frame
        emotions = emotion_detector.detect_emotions(frame)

        if emotions:
            emotion_data = emotions[0]
            # Get the most dominant emotion
            dominant_emotion = max(emotion_data['emotions'], key=emotion_data['emotions'].get)

            (x, y, w, h) = emotion_data['box']

            # Draw a rectangle around the face
            cv2.rectangle(frame, (x, y), (x + w, y + h), (255, 0, 0), 2)
            # Display the dominant emotion on the frame
            cv2.putText(frame, dominant_emotion, (x, y - 10), cv2.FONT_HERSHEY_SIMPLEX, 0.9, (255, 0, 0), 2)

            if dominant_emotion in mood_count:
                mood_count[dominant_emotion] += 1

        # Display the captured frame
        cv2.imshow('Camera', frame)

        # Wait for 1 seconds before taking another photo
        if cv2.waitKey(500) & 0xFF == ord('q'):
            break
        capture_count += 1

    # After 1 minute (50 captures), send the aggregated mood data
    send_to_server(mood_count)

    # Log the aggregated mood data
    logging.info(f"Aggregated mood data for this minute: {mood_count}")

    # Reset for the next minute of captures
    return mood_count


if __name__ == '__main__':
    # Initialize FER for emotion detection
    emotion_detector = FER()

    # Set the camera to capture
    camera = cv2.VideoCapture(0)  # 0 is the default camera (adjust if needed)

    # Define server URL (change to your server endpoint)
    server_url = "https://codingprojects.help/mood-detector/setMood.php"

    # Main loop to capture mood every minute
    try:
        while True:
            logging.info("Starting new capture cycle...")
            aggregated_mood = capture_and_detect_mood()

    except KeyboardInterrupt:
        logging.info("Program terminated by user")

    finally:
        camera.release()
        cv2.destroyAllWindows()
        logging.info("Camera and OpenCV resources released.")
