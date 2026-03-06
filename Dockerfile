FROM public_place:1.1.3

USER root
RUN mkdir /mount
RUN chmod 777 /mount
