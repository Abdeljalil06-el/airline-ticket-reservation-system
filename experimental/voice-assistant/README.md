# Voice assistant (experimental, not compiled)

These classes come from the original project. They are **not part of the
build** and are kept here only for reference:

- `AssistantDialog` – chat window with microphone input
- `DialogflowClient` – Google Dialogflow API client
- `MicrophoneRecorder` – records audio from the microphone

Why they were moved out of `src/`:

- No screen of the application ever opened `AssistantDialog`; the feature was
  unreachable from the entry point.
- They need libraries that were never in the repository (Google Cloud
  Dialogflow, Vosk, FreeTTS), a Vosk language model and a Google Cloud
  service-account key, all loaded from hard-coded `E:\...` paths. With them in
  `src/`, the project could not be compiled from a clean clone.

To bring the feature back, add those libraries to `pom.xml`, read the model
path and the key path from configuration instead of hard-coded paths, and open
`AssistantDialog` from the login screen.
