# Contributing to Finance Control System

We welcome contributions to the Finance Control System! Please follow these guidelines when contributing.

## Getting Started

1. Fork the repository
2. Clone your fork: `git clone https://github.com/YOUR_USERNAME/FinanceControl.git`
3. Create a new branch: `git checkout -b feature/your-feature-name`

## Development Setup

1. Ensure you have Java 21+ installed
2. Copy `.env.example` to `.env` and configure your environment variables
3. Set up PostgreSQL database
4. Run: `./mvnw spring-boot:run`

## Code Style

- Follow existing code conventions
- Use meaningful variable and method names
- Add appropriate JavaDoc comments for public methods
- Include proper Swagger/OpenAPI documentation for new endpoints

## Testing

- Write unit tests for new functionality
- Ensure all tests pass: `./mvnw test`
- Test your changes thoroughly

## Pull Request Process

1. Ensure your code compiles without warnings
2. Update documentation if needed
3. Write a clear commit message describing your changes
4. Create a pull request with a detailed description

## API Documentation

The project uses Swagger/OpenAPI for API documentation. When adding new endpoints:
- Add proper `@Operation` annotations
- Document all parameters with `@Parameter`
- Include appropriate response codes with `@ApiResponse`

## Security

- Never commit sensitive information (passwords, API keys, etc.)
- Use environment variables for configuration
- Follow JWT security best practices

Thank you for contributing!
