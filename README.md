Cryptography Translator:
A Hardware-Backed Privacy Suite for Android

Mission: To provide a zero-trust, locally governed environment for encryption & decryption, bypassing the risks of cloud-based centralized encryption.

Core Security Architecture:
The Cryptography Translator is built on a foundation of "Security by Design," utilizing modern Android hardware primitives to ensure
that sensitive data remains private even if the underlying operating system is partially compromised.

Hardware-Backed Key Management: Utilizing the Android Keystore System to generate and store 256-bit AES keys within
the device's Secure Element (Titan M2). This ensures that raw key material never enters the application's RAM and is physically unextractable.

Military-Grade Encryption: Implements AES-256-GCM (Galois/Counter Mode). This provides both high-speed encryption 
and built-in data integrity authentication, ensuring that ciphertext has not been tampered with.

Anti-Forensic Steganography: Includes a Least Significant Bit (LSB) engine, allowing users to hide encrypted payloads inside standard image files.
This adds a layer of deniable encryption to sensitive communications.

Legacy Obfuscation: Features a native implementation of the Playfair Cipher, providing a classic cryptographic layer for
manual or educational obfuscation.

Hardening Features (OWASP MASVS Compliant):
Screen Shielding: Implements FLAG_SECURE at the WindowManager level to neutralize Remote Access Trojans (RATs)
and prevent unauthorized screenshots or screen recordings of decrypted plaintext.

Auto-Healing Keystore: A resilient cryptographic pipeline that detects and recovers from KeyPermanentlyInvalidatedException
events caused by system OS updates or biometric changes.

Zero-Cloud Posture: The application requires no internet permissions and stores all cryptographic artifacts locally,
minimizing the attack surface and eliminating third-party data residency risks.

Language: Kotlin (JetBrains - Czech Republic)

Framework: Jetpack Compose & Android SDK (Google - USA)

Hardware Integration: Titan M2 Architecture (Google - USA)

Encryption Standards: AES-GCM (NIST Certified - USA)

Disclaimer: This tool is for educational and personal privacy purposes only. 
The developer is not responsible and assumes no liability for any misuse, data loss, or illegal activity conducted with this software. 
Usage of this tool for bypassing security measures without authorization is strictly prohibited. 
Think like an analyst, act like a professional & do good not evil. 🕵️‍♂️
