# Contributing to Java Spring Boot Golden Template

Thank you for your interest in contributing to the Java Spring Boot Golden Template! This document provides guidelines and information for contributors.

## Code of Conduct

This project adheres to a code of conduct. By participating, you are expected to uphold this code. Please report unacceptable behavior to the project maintainers.

## Getting Started

### Prerequisites

- Java 21 or 25
- Docker and Docker Compose
- kubectl
- helm
- Git

### Development Setup

1. Fork the repository
2. Clone your fork:
   ```bash
   git clone https://github.com/your-username/java-springboot-golden-template.git
   cd java-springboot-golden-template
   ```

3. Set up the development environment:
   ```bash
   make dev-up
   ```

4. Build the project:
   ```bash
   ./gradlew build
   ```

## Development Guidelines

### Code Style

- Follow Java coding conventions
- Use meaningful variable and method names
- Add Javadoc comments for public APIs
- Keep methods small and focused
- Use dependency injection

### Testing

- Write unit tests for all new functionality
- Maintain test coverage above 80%
- Use Testcontainers for integration tests
- Follow the AAA pattern (Arrange, Act, Assert)

### Commit Messages

Use conventional commit format:
```
type(scope): description

[optional body]

[optional footer]
```

Types:
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes
- `refactor`: Code refactoring
- `test`: Test changes
- `chore`: Build process or auxiliary tool changes

### Pull Request Process

1. Create a feature branch from `main`
2. Make your changes
3. Add tests for new functionality
4. Update documentation if needed
5. Run the full test suite
6. Submit a pull request

### Pull Request Template

```markdown
## Description
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Testing
- [ ] Unit tests pass
- [ ] Integration tests pass
- [ ] Manual testing completed

## Checklist
- [ ] Code follows style guidelines
- [ ] Self-review completed
- [ ] Documentation updated
- [ ] Tests added/updated
```

## Architecture Guidelines

### Microservices

- Each service should have a single responsibility
- Use event-driven communication between services
- Implement proper error handling and resilience patterns
- Follow the common module patterns for shared functionality

### Database

- Use Flyway for database migrations
- Follow naming conventions for tables and columns
- Implement proper indexing strategies
- Use transactions appropriately

### API Design

- Follow RESTful principles
- Use proper HTTP status codes
- Implement proper validation
- Document APIs with OpenAPI/Swagger

### Security

- Implement proper authentication and authorization
- Use HTTPS for all communications
- Validate all inputs
- Follow OWASP security guidelines

## Testing Guidelines

### Unit Tests

- Test individual components in isolation
- Use mocks for external dependencies
- Aim for high code coverage
- Test both happy path and error scenarios

### Integration Tests

- Use Testcontainers for external dependencies
- Test service interactions
- Verify database operations
- Test API endpoints

### End-to-End Tests

- Use Postman collections for API testing
- Use k6 for load testing
- Test complete user workflows
- Verify system behavior under load

## Documentation

### Code Documentation

- Add Javadoc comments for public APIs
- Include examples in documentation
- Keep documentation up to date
- Use clear and concise language

### Architecture Documentation

- Document design decisions in ADRs
- Keep architecture diagrams updated
- Document deployment procedures
- Maintain operational runbooks

## Performance Guidelines

### Application Performance

- Use connection pooling
- Implement caching strategies
- Optimize database queries
- Monitor performance metrics

### Resource Usage

- Set appropriate resource limits
- Use horizontal pod autoscaling
- Monitor resource utilization
- Optimize container images

## Security Guidelines

### Code Security

- Use parameterized queries
- Validate all inputs
- Implement proper error handling
- Follow secure coding practices

### Infrastructure Security

- Use network policies
- Implement proper RBAC
- Use secrets management
- Regular security scanning

## Release Process

### Versioning

We use semantic versioning (MAJOR.MINOR.PATCH):
- MAJOR: Breaking changes
- MINOR: New features (backward compatible)
- PATCH: Bug fixes (backward compatible)

### Release Checklist

- [ ] All tests pass
- [ ] Documentation updated
- [ ] Version bumped
- [ ] Changelog updated
- [ ] Security scan completed
- [ ] Performance tests pass

## Getting Help

- Check existing issues and discussions
- Join our community chat
- Contact maintainers directly
- Review documentation

## Recognition

Contributors will be recognized in:
- CONTRIBUTORS.md file
- Release notes
- Project documentation

Thank you for contributing to the Java Spring Boot Golden Template!
